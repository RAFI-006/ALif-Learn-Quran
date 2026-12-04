package com.alif.app.ml.model

import com.alif.app.core.common.AppScope
import com.alif.app.core.common.DispatcherProvider
import com.alif.app.core.domain.repository.ContentItem
import com.alif.app.core.domain.repository.ManifestRepository
import com.alif.app.core.platform.DownloadConditions
import com.alif.app.core.sync.ContentSync
import com.alif.app.resources.Res
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Noor's listening model: the 299 MB ONNX file is NOT bundled. It is downloaded once (with meta + scorer)
 * from the URLs in `config/manifest`, verified, and then everything runs offline.
 * Debug switch: no model URL in the manifest = use the model file already copied onto the phone.
 */
interface ModelRepository {
    val state: StateFlow<ModelState>

    /** True when the download keeps going after the learner leaves the app (Android). */
    val downloadsInBackground: Boolean

    /** Ready check, then pre-checks (internet, space, mobile data), then starts the download. */
    suspend fun ensureModel(userConfirmedCellular: Boolean = false)
    suspend fun retry()

    /** Stops the download; the `.part` is kept so [retry] resumes. */
    fun cancel()

    /** ONNX could not open the model: forget it, so the next [ensureModel] downloads it again. */
    suspend fun discardModel()
    suspend fun loadMeta(ready: ModelState.Ready): ModelMeta
    suspend fun loadScorerConfig(ready: ModelState.Ready): ScorerConfig
}

class ModelRepositoryImpl(
    private val planner: ModelPlanner,
    private val installer: ModelInstaller,
    private val runner: ModelDownloadRunner,
    private val conditions: DownloadConditions,
    private val contentSync: ContentSync,
    private val manifests: ManifestRepository,
    private val store: ModelStore,
    private val fs: FileSystem,
    private val dispatchers: DispatcherProvider,
    scope: AppScope,
) : ModelRepository {
    private val _state = MutableStateFlow<ModelState>(ModelState.NotInstalled)
    override val state: StateFlow<ModelState> = _state.asStateFlow()
    override val downloadsInBackground: Boolean get() = runner.runsInBackground

    private val lock = Mutex()
    private var cellularConfirmed = false
    private var isCancelled = false

    init {
        runner.status.onEach(::onRunnerStatus).launchIn(scope)
    }

    /** Disk and network checks: never on the main thread. */
    override suspend fun ensureModel(userConfirmedCellular: Boolean) = withContext(dispatchers.io) {
        lock.withLock { checkAndStart(userConfirmedCellular) }
    }

    override suspend fun retry() = ensureModel(cellularConfirmed)

    private suspend fun checkAndStart(userConfirmedCellular: Boolean) {
        cellularConfirmed = cellularConfirmed || userConfirmedCellular
        if (_state.value.isBusy) return
        val plan = currentPlan()
        val ready = plan.readyOrNull()
        if (ready != null) return showReady(ready)
        val blocked = preCheck(plan)
        if (blocked != null) _state.value = blocked else startDownload(plan)
    }

    override fun cancel() {
        if (!_state.value.isBusy) return
        isCancelled = true
        runner.cancel()
        _state.value = ModelState.Failed(ModelFailure.CANCELLED, canRetry = true)
    }

    override suspend fun discardModel() = withContext(dispatchers.io) { lock.withLock { forgetBrokenModel() } }

    private suspend fun forgetBrokenModel() {
        val ready = _state.value as? ModelState.Ready ?: return
        val path = ready.modelPath.toPath()
        if (!path.isDownloaded()) {
            _state.value = ModelState.Failed(ModelFailure.BROKEN_FILE, canRetry = true)
            return
        }
        manifests.forget(ContentItem.MODEL)
        fs.delete(path, mustExist = false)
        _state.value = ModelState.NotInstalled
    }

    override suspend fun loadMeta(ready: ModelState.Ready): ModelMeta = MlJson.decodeFromString(readJson(ready.metaPath, BUNDLED_META))

    override suspend fun loadScorerConfig(ready: ModelState.Ready): ScorerConfig =
        MlJson.decodeFromString(readJson(ready.scorerPath, BUNDLED_SCORER))

    /** No manifest on the phone yet (first launch): fetch it once before deciding anything. */
    private suspend fun currentPlan(): ModelPlan {
        val plan = planner.plan()
        if (plan.hasManifest || !conditions.hasNetwork()) return plan
        contentSync.refresh()
        return planner.plan()
    }

    private fun preCheck(plan: ModelPlan): ModelState? = when {
        !conditions.hasNetwork() -> ModelState.Failed(ModelFailure.OFFLINE, canRetry = true)
        plan.isModelMissing -> ModelState.Failed(ModelFailure.NOT_HOSTED, canRetry = true)
        conditions.freeBytes(store.root.toString()) < plan.bytesNeeded * SPACE_HEADROOM -> ModelState.Failed(ModelFailure.STORAGE, canRetry = true)
        !conditions.isOnUnmeteredNetwork() && !cellularConfirmed -> ModelState.NeedsConfirmation(plan.bytesNeeded, onCellular = true)
        else -> null
    }

    private fun startDownload(plan: ModelPlan) {
        isCancelled = false
        _state.value = ModelState.Downloading(0L, plan.bytesNeeded)
        runner.start()
    }

    private suspend fun showReady(ready: ModelState.Ready) {
        _state.value = ready
        installer.cleanup()
    }

    /** Running/verifying always shows (also a job still running from before); results only end our own job. */
    private suspend fun onRunnerStatus(status: DownloadStatus) {
        when (status) {
            DownloadStatus.Idle -> Unit
            is DownloadStatus.Running -> if (!isCancelled && status.bytesTotal > 0) _state.value = ModelState.Downloading(status.bytesDone, status.bytesTotal)
            DownloadStatus.Verifying -> if (!isCancelled) _state.value = ModelState.Verifying
            DownloadStatus.Succeeded -> if (_state.value.isBusy) finishInstall()
            is DownloadStatus.Failed -> if (_state.value.isBusy) _state.value = ModelState.Failed(status.reason, canRetry = true)
        }
    }

    private suspend fun finishInstall() = lock.withLock {
        val ready = planner.plan().readyOrNull()
        if (ready != null) showReady(ready) else _state.value = ModelState.Failed(ModelFailure.UNKNOWN, canRetry = true)
    }

    private fun Path.isDownloaded(): Boolean = normalized().toString().startsWith(store.root.normalized().toString())

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun readJson(path: String?, bundled: String): String = withContext(dispatchers.io) {
        path?.let { fs.read(it.toPath()) { readUtf8() } } ?: Res.readBytes(bundled).decodeToString()
    }

    private companion object {
        const val SPACE_HEADROOM = 1.2
        const val BUNDLED_META = "files/ml/alif_model_meta.json"
        const val BUNDLED_SCORER = "files/ml/alif_letter_scorer.json"
    }
}
