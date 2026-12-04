package com.alif.app.ml.download

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.alif.app.ml.download.ModelWork.toStatus
import com.alif.app.ml.model.DownloadStatus
import com.alif.app.ml.model.ModelDownloadRunner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Android: the download runs as unique work, so it never runs twice and survives leaving the app.
 * The repository reads progress from WorkInfo. Cancelling keeps the `.part` for the next start.
 */
class WorkManagerModelDownloadRunner(private val context: Context) : ModelDownloadRunner {
    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    override val status: Flow<DownloadStatus> =
        workManager.getWorkInfosForUniqueWorkFlow(ModelWork.NAME).map { it.firstOrNull().toStatus() }

    override val runsInBackground: Boolean = true

    override fun start() {
        workManager.enqueueUniqueWork(ModelWork.NAME, ExistingWorkPolicy.KEEP, request())
    }

    override fun cancel() {
        workManager.cancelUniqueWork(ModelWork.NAME)
    }

    private fun request() = OneTimeWorkRequestBuilder<ModelDownloadWorker>()
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .build()
}
