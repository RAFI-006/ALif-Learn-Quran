package com.alif.app.feature.lesson.domain

import com.alif.app.core.common.AppScope
import com.alif.app.core.domain.model.VoiceRecording
import com.alif.app.core.domain.repository.ConfigRepository
import com.alif.app.core.domain.repository.RecordingRepository
import kotlinx.coroutines.launch

/**
 * Beta voice collection: keeps the recording for training only when `config/app.featureFlags.uploadVoiceRecordings`
 * is true (set in `alif-dev` only). Runs in [AppScope], off the main thread, so it never delays the result
 * and still finishes if the learner leaves the lesson. A failed save is dropped: it never reaches the learner.
 */
class SaveRecordingUseCase(
    private val config: ConfigRepository,
    private val recordings: RecordingRepository,
    private val appScope: AppScope,
) {
    operator fun invoke(recording: VoiceRecording) {
        appScope.launch { saveIfCollecting(recording) }
    }

    private suspend fun saveIfCollecting(recording: VoiceRecording) {
        if (config.current().uploadsRecordings) recordings.save(recording)
    }
}
