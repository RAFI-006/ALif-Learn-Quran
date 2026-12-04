package com.alif.app.core.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.alif.app.core.common.AppResult

/** Runs one sync pass. A failure asks WorkManager to retry with exponential back-off. */
class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val sync: SyncManager,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = when (sync.syncNow()) {
        is AppResult.Success -> Result.success()
        is AppResult.Failure -> Result.retry()
    }
}
