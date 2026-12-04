package com.alif.app.core.platform

import platform.Network.nw_path_get_status
import platform.Network.nw_path_is_constrained
import platform.Network.nw_path_is_expensive
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.dispatch_get_global_queue
import platform.darwin.dispatch_semaphore_create
import platform.darwin.dispatch_semaphore_signal
import platform.darwin.dispatch_semaphore_wait
import platform.darwin.dispatch_time
import kotlin.concurrent.Volatile

/** The network as iOS sees it. Expensive = cellular or a personal hotspot; constrained = Low Data Mode. */
internal data class NetworkSnapshot(val isOnline: Boolean, val isExpensive: Boolean)

/** One NWPathMonitor for the whole app, started on first use. */
internal object NetworkPath {
    private const val FIRST_UPDATE_WAIT_NS = 1_000_000_000L
    private const val QOS_UTILITY = 0x11L

    @Volatile private var latest: NetworkSnapshot? = null
    private val firstUpdate = dispatch_semaphore_create(0)
    private val monitor by lazy { startMonitor() }

    /** Waits up to a second for the very first reading; after that it answers at once. */
    fun current(): NetworkSnapshot {
        monitor
        latest?.let { return it }
        dispatch_semaphore_wait(firstUpdate, dispatch_time(DISPATCH_TIME_NOW, FIRST_UPDATE_WAIT_NS))
        return latest ?: NetworkSnapshot(isOnline = false, isExpensive = true)
    }

    private fun startMonitor() = nw_path_monitor_create().also { m ->
        nw_path_monitor_set_update_handler(m) { path ->
            latest = NetworkSnapshot(
                isOnline = nw_path_get_status(path) == nw_path_status_satisfied,
                isExpensive = nw_path_is_expensive(path) || nw_path_is_constrained(path),
            )
            dispatch_semaphore_signal(firstUpdate)
        }
        nw_path_monitor_set_queue(m, dispatch_get_global_queue(QOS_UTILITY, 0u))
        nw_path_monitor_start(m)
    }
}
