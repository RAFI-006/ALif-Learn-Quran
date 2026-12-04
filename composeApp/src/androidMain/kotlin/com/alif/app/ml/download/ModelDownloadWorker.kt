package com.alif.app.ml.download

import android.app.Notification
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.alif.app.ml.model.InstallProgress
import com.alif.app.ml.model.InstallResult
import com.alif.app.ml.model.ModelInstaller

/**
 * Downloads Noor's listening model as a long-running foreground job (type dataSync), with a progress
 * notification, so it keeps going when the learner leaves the app. Progress goes to WorkInfo for the
 * repository; the installer does the real work (resume, retries, checksum, install).
 */
class ModelDownloadWorker(
    context: Context,
    params: WorkerParameters,
    private val installer: ModelInstaller,
    private val notifications: ModelDownloadNotifications,
) : CoroutineWorker(context, params) {
    private var lastPercent = -1

    override suspend fun doWork(): Result {
        setForegroundSafely(notifications.progress(0L, 0L, pauseIntent()))
        return when (val result = installer.install(::report)) {
            InstallResult.Installed -> succeed()
            is InstallResult.Failed -> Result.failure(workDataOf(ModelWork.KEY_REASON to result.reason.name))
        }
    }

    override suspend fun getForegroundInfo(): ForegroundInfo = foregroundInfo(notifications.progress(0L, 0L, pauseIntent()))

    private suspend fun succeed(): Result {
        notifications.showReady()
        return Result.success()
    }

    /** WorkInfo and the notification are only updated when the whole percent changes. */
    private suspend fun report(progress: InstallProgress) = when (progress) {
        is InstallProgress.Downloading -> reportBytes(progress)
        InstallProgress.Verifying -> reportVerifying()
    }

    private suspend fun reportBytes(progress: InstallProgress.Downloading) {
        val percent = ModelWork.percentOf(progress.bytesDone, progress.bytesTotal)
        if (percent == lastPercent) return
        lastPercent = percent
        setProgress(ModelWork.progressData(progress.bytesDone, progress.bytesTotal))
        notifications.update(notifications.progress(progress.bytesDone, progress.bytesTotal, pauseIntent()))
    }

    private suspend fun reportVerifying() {
        lastPercent = -1
        setProgress(ModelWork.verifyingData())
        notifications.update(notifications.verifying())
    }

    private fun pauseIntent() = WorkManager.getInstance(applicationContext).createCancelPendingIntent(id)

    /** Android 12+ may refuse a foreground start from the background; the job still runs, just without it. */
    private suspend fun setForegroundSafely(notification: Notification) {
        try {
            setForeground(foregroundInfo(notification))
        } catch (e: IllegalStateException) {
            // Keep downloading as a normal job; resume covers it if the system stops it later.
        }
    }

    private fun foregroundInfo(notification: Notification): ForegroundInfo =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(ModelDownloadNotifications.PROGRESS_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(ModelDownloadNotifications.PROGRESS_ID, notification)
        }
}
