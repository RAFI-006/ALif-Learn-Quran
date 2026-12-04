package com.alif.app.core.sync

/** Exponential back-off after failed syncs: 30 s, 60 s, 2 min … capped at 1 h. Reset by a success. */
class SyncBackOff(
    private val baseMs: Long = SyncConfig.BACKOFF_BASE_MS,
    private val maxMs: Long = SyncConfig.BACKOFF_MAX_MS,
) {
    private var failures = 0
    private var nextAllowedAt = 0L

    fun canRun(now: Long) = now >= nextAllowedAt

    fun onSuccess() {
        failures = 0
        nextAllowedAt = 0L
    }

    fun onFailure(now: Long) {
        failures++
        nextAllowedAt = now + delayMs(failures)
    }

    fun delayMs(failures: Int): Long =
        minOf(maxMs, baseMs shl (failures - 1).coerceIn(0, SyncConfig.BACKOFF_MAX_DOUBLINGS))
}
