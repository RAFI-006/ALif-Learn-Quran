package com.alif.app.ml.model

import com.alif.app.core.common.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What the running download job reports (Android reads it from WorkInfo). */
sealed interface DownloadStatus {
    data object Idle : DownloadStatus
    data class Running(val bytesDone: Long, val bytesTotal: Long) : DownloadStatus
    data object Verifying : DownloadStatus
    data object Succeeded : DownloadStatus
    data class Failed(val reason: ModelFailure) : DownloadStatus
}

/** Runs [ModelInstaller] somewhere: Android WorkManager (foreground job) or in-process (iOS, tests). */
interface ModelDownloadRunner {
    val status: Flow<DownloadStatus>

    /** True when the download keeps going after the learner leaves the app. */
    val runsInBackground: Boolean

    /** Starts the job unless one is already running (never twice). */
    fun start()

    /** Stops the job; the `.part` stays, so the next start resumes. */
    fun cancel()
}

/**
 * Runs the installer in an app-wide coroutine. iOS uses this for now: the download only runs while the app
 * is open, and the `.part` resume covers interruptions.
 * TODO: iOS background download with a background URLSession, so it continues when the app is closed.
 */
class InProcessModelDownloadRunner(
    private val installer: ModelInstaller,
    private val scope: CoroutineScope,
    private val dispatchers: DispatcherProvider,
) : ModelDownloadRunner {
    private val _status = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle)
    override val status: Flow<DownloadStatus> = _status.asStateFlow()
    override val runsInBackground: Boolean = false
    private var job: Job? = null

    override fun start() {
        if (job?.isActive == true) return
        _status.value = DownloadStatus.Running(0L, 0L)
        job = scope.launch(dispatchers.io) { _status.value = installer.install(::report).toStatus() }
    }

    override fun cancel() {
        job?.cancel()
        job = null
        _status.value = DownloadStatus.Idle
    }

    private fun report(progress: InstallProgress) {
        _status.value = progress.toStatus()
    }
}

fun InstallProgress.toStatus(): DownloadStatus = when (this) {
    is InstallProgress.Downloading -> DownloadStatus.Running(bytesDone, bytesTotal)
    InstallProgress.Verifying -> DownloadStatus.Verifying
}

fun InstallResult.toStatus(): DownloadStatus = when (this) {
    InstallResult.Installed -> DownloadStatus.Succeeded
    is InstallResult.Failed -> DownloadStatus.Failed(reason)
}
