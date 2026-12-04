package com.alif.app.testing

import com.alif.app.core.common.AppResult
import com.alif.app.core.data.mapper.toEntity
import com.alif.app.core.data.remote.RecordingRemoteDataSource
import com.alif.app.core.data.remote.model.AppConfigDoc
import com.alif.app.core.data.repository.ConfigRepositoryImpl
import com.alif.app.core.domain.model.VoiceRecording
import com.alif.app.core.domain.repository.ConfigRepository
import com.alif.app.core.domain.repository.RecordingRepository
import com.alif.app.core.sync.SyncScheduler

/** `config/app` with the beta `uploadVoiceRecordings` flag on or off; `null` = flag missing. */
fun recordingConfig(uploadVoiceRecordings: Boolean?): ConfigRepository {
    val flags = uploadVoiceRecordings?.let { mapOf("uploadVoiceRecordings" to it) }.orEmpty()
    val dao = FakeContentDao().apply { config.value = AppConfigDoc(featureFlags = flags).toEntity(fetchedAt = 0) }
    return ConfigRepositoryImpl(dao)
}

class FakeRecordingRepository : RecordingRepository {
    val saved = mutableListOf<VoiceRecording>()

    override suspend fun save(recording: VoiceRecording): AppResult<Unit> {
        saved += recording
        return AppResult.Success(Unit)
    }
}

class FakeRecordingRemote : RecordingRemoteDataSource {
    val uploads = mutableMapOf<String, ByteArray>()
    var failing = false

    override suspend fun uploadWav(storagePath: String, bytes: ByteArray) {
        if (failing) error("offline")
        uploads[storagePath] = bytes
    }
}

class FakeSyncScheduler : SyncScheduler {
    var requests = 0

    override fun requestSync() {
        requests++
    }

    override fun schedulePeriodic() = Unit
}
