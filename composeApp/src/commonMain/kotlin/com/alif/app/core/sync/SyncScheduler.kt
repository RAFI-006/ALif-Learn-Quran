package com.alif.app.core.sync

/**
 * When sync runs (schema §5). Android: WorkManager with a network constraint and exponential retry.
 * iOS: on request and when the app comes to the foreground, with [SyncBackOff].
 */
interface SyncScheduler {
    /** Sync soon (when online). Called after local changes and on sign-in. */
    fun requestSync()

    /** Background / foreground triggers; safe to call more than once. */
    fun schedulePeriodic()
}
