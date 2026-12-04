package com.alif.app.core.data.repository

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.DispatcherProvider
import com.alif.app.core.common.onSuccess
import com.alif.app.core.common.runCatchingApp
import com.alif.app.core.data.recording.RecordingFiles
import com.alif.app.core.data.recording.WavEncoder
import com.alif.app.core.data.remote.RecordingRemoteDataSource
import com.alif.app.core.data.session.LOCAL_UID
import com.alif.app.core.data.session.UserIdProvider
import com.alif.app.core.domain.model.LetterIds
import com.alif.app.core.domain.model.VoiceRecording
import com.alif.app.core.domain.repository.ConfigRepository
import com.alif.app.core.domain.repository.RecordingRepository
import com.alif.app.core.sync.RecordingUpload
import com.alif.app.core.sync.SyncScheduler
import com.alif.app.ml.audio.SAMPLE_RATE
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path

/**
 * Beta voice collection (docs/context/ALIF — Beta voice collection.md). A WAV is written to app storage
 * and uploaded by the next sync pass (Android: WorkManager, network required, back-off); it is deleted
 * from the phone once it is in Storage. A failed upload leaves the file for the next pass.
 */
class RecordingRepositoryImpl(
    private val users: UserIdProvider,
    private val config: ConfigRepository,
    private val files: RecordingFiles,
    private val fs: FileSystem,
    private val remote: RecordingRemoteDataSource,
    private val sync: SyncScheduler,
    private val dispatchers: DispatcherProvider,
) : RecordingRepository, RecordingUpload {

    override suspend fun save(recording: VoiceRecording): AppResult<Unit> {
        val uid = users.uid.value
        if (uid == LOCAL_UID) return AppResult.Success(Unit)
        return runCatchingApp(::storageError) { withContext(dispatchers.io) { write(uid, recording) } }
            .onSuccess { sync.requestSync() }
    }

    override suspend fun uploadPending(): AppResult<Int> {
        val uid = users.uid.value
        if (uid == LOCAL_UID) return AppResult.Success(0)
        return runCatchingApp(::uploadError) { withContext(dispatchers.io) { uploadOrDiscard(uid) } }
    }

    private fun write(uid: String, recording: VoiceRecording) {
        val file = recording.fileFor(uid)
        fs.createDirectories(files.folder(uid))
        fs.write(file) { write(WavEncoder.encode(recording.samples, SAMPLE_RATE)) }
    }

    private fun VoiceRecording.fileFor(uid: String): Path =
        files.file(uid, LetterIds.idOf(glyph), mode.id, result.id, attemptId)

    private suspend fun uploadOrDiscard(uid: String): Int {
        val waiting = waitingFiles(uid)
        if (!config.current().uploadsRecordings) return discard(waiting)
        waiting.forEach { upload(uid, it) }
        return waiting.size
    }

    /** Flag off: nothing may leave the phone, so recordings saved while it was on are dropped. */
    private fun discard(waiting: List<Path>): Int {
        waiting.forEach(fs::delete)
        return 0
    }

    private fun waitingFiles(uid: String): List<Path> =
        fs.listOrNull(files.folder(uid)).orEmpty().filter(files::isRecording)

    private suspend fun upload(uid: String, file: Path) {
        remote.uploadWav(files.storagePath(uid, file), fs.read(file) { readByteArray() })
        fs.delete(file)
    }
}

private fun storageError(error: Throwable): AppError = AppError.Storage(error.message)

private fun uploadError(error: Throwable): AppError = AppError.Network(error.message)
