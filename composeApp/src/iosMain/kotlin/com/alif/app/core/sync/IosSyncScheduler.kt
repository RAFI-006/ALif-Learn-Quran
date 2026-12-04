package com.alif.app.core.sync

import com.alif.app.core.common.AppResult
import com.alif.app.core.common.AppScope
import com.alif.app.core.common.Clock
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplicationWillEnterForegroundNotification

// TODO: iOS phase — add BGTaskScheduler for background refresh; foreground + on-request covers the MVP.
/** Syncs on request and when the app returns to the foreground, with [SyncBackOff] after failures. */
class IosSyncScheduler(
    private val sync: SyncManager,
    private val appScope: AppScope,
    private val clock: Clock,
) : SyncScheduler {
    private val backOff = SyncBackOff()
    private var job: Job? = null
    private var observing = false

    override fun requestSync() {
        if (job?.isActive == true || !backOff.canRun(clock.now())) return
        job = appScope.launch { runOnce() }
    }

    override fun schedulePeriodic() {
        if (observing) return
        observing = true
        NSNotificationCenter.defaultCenter.addObserverForName(
            UIApplicationWillEnterForegroundNotification, null, NSOperationQueue.mainQueue,
        ) { _ -> requestSync() }
    }

    private suspend fun runOnce() = when (sync.syncNow()) {
        is AppResult.Success -> backOff.onSuccess()
        is AppResult.Failure -> backOff.onFailure(clock.now())
    }
}
