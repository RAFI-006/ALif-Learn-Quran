package com.alif.app.core.sync

import com.alif.app.core.common.AppResult

/**
 * Beta voice collection: uploads the signed-in learner's saved WAVs, deleting each one once it is up.
 * With the `uploadVoiceRecordings` flag off it uploads nothing and deletes what is waiting.
 */
fun interface RecordingUpload {
    /** Number of recordings uploaded in this pass. */
    suspend fun uploadPending(): AppResult<Int>
}
