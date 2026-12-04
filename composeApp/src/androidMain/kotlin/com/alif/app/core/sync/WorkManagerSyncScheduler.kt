package com.alif.app.core.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * One-off sync when online (waits for the network, so it also covers "connectivity returns"), plus a
 * periodic sync. Uploads are idempotent, so replacing a running one-off request is safe.
 */
class WorkManagerSyncScheduler(private val context: Context) : SyncScheduler {

    override fun requestSync() {
        WorkManager.getInstance(context).enqueueUniqueWork(ONE_OFF, ExistingWorkPolicy.REPLACE, oneOff())
    }

    override fun schedulePeriodic() {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, periodic())
    }

    private fun oneOff() = OneTimeWorkRequestBuilder<SyncWorker>()
        .setConstraints(online)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, SyncConfig.BACKOFF_BASE_MS, TimeUnit.MILLISECONDS)
        .build()

    private fun periodic() = PeriodicWorkRequestBuilder<SyncWorker>(SyncConfig.PERIODIC_SYNC_HOURS, TimeUnit.HOURS)
        .setConstraints(online)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, SyncConfig.BACKOFF_BASE_MS, TimeUnit.MILLISECONDS)
        .build()

    private companion object {
        const val ONE_OFF = "alif-sync"
        const val PERIODIC = "alif-sync-periodic"
        val online = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
    }
}
