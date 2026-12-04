package com.alif.app.core.sync

import com.alif.app.core.common.AppScope
import com.alif.app.core.data.session.LOCAL_UID
import com.alif.app.core.data.session.UserIdProvider
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/** App start + sign-in triggers. Local changes request a sync from the repositories. */
class SyncTriggers(
    private val scheduler: SyncScheduler,
    private val users: UserIdProvider,
    private val appScope: AppScope,
) {
    fun start() {
        scheduler.schedulePeriodic()
        users.uid.filter { it != LOCAL_UID }.onEach { scheduler.requestSync() }.launchIn(appScope)
    }
}
