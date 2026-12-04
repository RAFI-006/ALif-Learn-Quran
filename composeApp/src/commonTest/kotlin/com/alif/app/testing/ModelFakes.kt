package com.alif.app.testing

import com.alif.app.core.common.AppResult
import com.alif.app.core.common.AppScope
import com.alif.app.core.common.Clock
import com.alif.app.core.common.DispatcherProvider
import com.alif.app.core.data.content.ModelFiles
import com.alif.app.core.data.mapper.toEntity
import com.alif.app.core.data.remote.model.ManifestDoc
import com.alif.app.core.data.remote.model.ManifestItemDoc
import com.alif.app.core.data.repository.ManifestRepositoryImpl
import com.alif.app.core.platform.DownloadConditions
import com.alif.app.core.sync.ContentSync
import com.alif.app.ml.model.InProcessModelDownloadRunner
import com.alif.app.ml.model.ModelDownloader
import com.alif.app.ml.model.ModelInstaller
import com.alif.app.ml.model.ModelPlanner
import com.alif.app.ml.model.ModelRepositoryImpl
import com.alif.app.ml.model.ModelSessionProvider
import com.alif.app.ml.model.ModelStore
import com.alif.app.ml.model.modelDownloadDefaults
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import okio.ByteString.Companion.toByteString
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem

class FakeDownloadConditions(
    var online: Boolean = true,
    var unmetered: Boolean = true,
    var freeBytes: Long = Long.MAX_VALUE,
) : DownloadConditions {
    override fun hasNetwork() = online
    override fun isOnUnmeteredNetwork() = unmetered
    override fun freeBytes(path: String) = freeBytes
}

class TestDispatchers(dispatcher: CoroutineDispatcher) : DispatcherProvider {
    override val main = dispatcher
    override val io = dispatcher
    override val default = dispatcher
}

/** One file as the server has it. */
class ServedFile(val url: String, val version: String, val bytes: ByteArray) {
    val sha256: String get() = bytes.toByteString().sha256().hex()
    fun toManifestItem(sha: String = sha256) = ManifestItemDoc(version = version, url = url, sha256 = sha, sizeBytes = bytes.size.toLong())
}

/**
 * The real download stack (planner, downloader, installer, in-process runner, repository) on a fake disk,
 * a fake network check and a fake HTTP server ([serve]). Every request is kept in [requests].
 */
class ModelTestRig(scope: TestScope) {
    val fs = FakeFileSystem()
    val store = ModelStore("/app/files/models".toPath())
    val localModel = ModelFiles("/sdcard/alif/models")
    val dao = FakeContentDao()
    val manifests = ManifestRepositoryImpl(dao)
    val conditions = FakeDownloadConditions()
    /** Appended one at a time by the fake server; read once the state has settled. */
    val requests = mutableListOf<HttpRequestData>()
    var serve: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData = { error("No server in this test") }
    var contentRefreshes = 0

    private val dispatchers = TestDispatchers(StandardTestDispatcher(scope.testScheduler))
    private val http = HttpClient(MockEngine { request -> respondTo(request) }) { modelDownloadDefaults() }
    val sessions = ModelSessionProvider(FakePhonemeModel())
    val planner = ModelPlanner(manifests, fs, localModel)
    /** Each reading is 250 ms later, so every chunk's progress is reported. */
    private var clockMs = 0L
    val installer = ModelInstaller(planner, ModelDownloader(http, fs, store), manifests, fs, store, sessions, Clock { clockMs += PROGRESS_STEP_MS; clockMs })
    val repo = ModelRepositoryImpl(
        planner, installer, InProcessModelDownloadRunner(installer, scope.backgroundScope, dispatchers), conditions,
        ContentSync { contentRefreshes++; AppResult.Success(Unit) }, manifests, store, fs, dispatchers, AppScope(dispatchers),
    )

    val meta = ServedFile("https://hf.co/alif/resolve/c1/alif_model_meta.json", "1.1.0", "{\"meta\":1}".encodeToByteArray())
    val scorer = ServedFile("https://hf.co/alif/resolve/c1/alif_letter_scorer.json", "alif-letter-1.1-family", "{\"scorer\":1}".encodeToByteArray())
    val model = ServedFile("https://hf.co/alif/resolve/c1/alif_phoneme_int8.onnx", "alif-phoneme-1.1.0", ByteArray(MODEL_BYTES) { (it * 31 % 251).toByte() })

    fun publish(model: ManifestItemDoc? = this.model.toManifestItem(), meta: ManifestItemDoc? = this.meta.toManifestItem(), scorer: ManifestItemDoc? = this.scorer.toManifestItem()) {
        dao.manifest = ManifestDoc(manifestVersion = 1, model = model, modelMeta = meta, scorer = scorer).toEntity(fetchedAt = 1, previous = dao.manifest)
    }

    private suspend fun MockRequestHandleScope.respondTo(request: HttpRequestData): HttpResponseData {
        requests += request
        return serve(request)
    }

    fun requestsFor(file: ServedFile) = requests.filter { it.url.toString() == file.url }

    private companion object {
        /** Several 64 KB chunks, so resume and progress really run. */
        const val MODEL_BYTES = 200_000
        const val PROGRESS_STEP_MS = 250L
    }
}
