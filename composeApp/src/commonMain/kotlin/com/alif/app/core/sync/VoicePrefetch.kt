package com.alif.app.core.sync

import com.alif.app.core.common.AppResult

/**
 * Schema §6 prefetch: downloads every line of the learner's teacher + language that isn't cached
 * (or whose text changed) in one batch call. Keys that failed are simply tried again next sync.
 */
fun interface VoicePrefetch {
    /** Number of lines downloaded in this pass. */
    suspend fun prefetch(): AppResult<Int>
}
