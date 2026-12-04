package com.alif.app.core.domain.repository

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.VoiceRecording

/** Beta voice collection: recordings saved as WAV on the phone, uploaded to Storage by the sync pass. */
interface RecordingRepository {
    /** Writes the WAV for the signed-in learner and asks for a sync. Signed out = nothing is saved. */
    suspend fun save(recording: VoiceRecording): AppResult<Unit>
}
