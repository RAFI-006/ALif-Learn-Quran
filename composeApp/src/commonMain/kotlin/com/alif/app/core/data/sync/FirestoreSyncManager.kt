package com.alif.app.core.data.sync

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.Clock
import com.alif.app.core.common.runCatchingApp
import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.data.local.db.dao.AttemptDao
import com.alif.app.core.data.local.db.dao.ProfileDao
import com.alif.app.core.data.local.db.dao.ProgressDao
import com.alif.app.core.data.local.db.entity.ProgressEntity
import com.alif.app.core.data.mapper.toDoc
import com.alif.app.core.data.mapper.toEntity
import com.alif.app.core.data.remote.UserRemoteDataSource
import com.alif.app.core.data.session.LOCAL_UID
import com.alif.app.core.data.session.UserIdProvider
import com.alif.app.core.sync.ContentSync
import com.alif.app.core.sync.RecordingUpload
import com.alif.app.core.sync.SyncConfig
import com.alif.app.core.sync.SyncManager
import com.alif.app.core.sync.SyncReport
import com.alif.app.core.sync.VoicePrefetch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.cancellation.CancellationException

/**
 * Schema §5: profile (newest wins), progress (merge), attempts (append-only upload, same id → same doc,
 * so a retry after a crash never duplicates), then server content (config, manifest, lines) and the
 * teacher-voice prefetch and, in the beta, the recording upload (all best effort). One pass at a time. Failed rows get `failed` +
 * `syncAttempts++`; the scheduler decides when to retry.
 */
class FirestoreSyncManager(
    private val users: UserIdProvider,
    private val remote: UserRemoteDataSource,
    private val profiles: ProfileDao,
    private val progress: ProgressDao,
    private val attempts: AttemptDao,
    private val content: ContentSync,
    private val voices: VoicePrefetch,
    private val recordings: RecordingUpload,
    private val clock: Clock,
) : SyncManager {
    private val mutex = Mutex()

    override suspend fun syncNow(): AppResult<SyncReport> {
        val uid = users.uid.value
        if (uid == LOCAL_UID) return AppResult.Success(SyncReport.SKIPPED)
        return mutex.withLock { runCatchingApp(::syncError) { syncUser(uid) } }
    }

    private suspend fun syncUser(uid: String): SyncReport {
        val hadProfile = profiles.get(uid) != null
        val profileUploaded = syncProfile(uid)
        return SyncReport(
            profileUploaded = profileUploaded,
            restoredProfile = !hadProfile && profiles.get(uid) != null,
            progressUploaded = syncProgress(uid),
            attemptsUploaded = uploadAttempts(uid),
            contentRefreshed = content.refresh() is AppResult.Success,
            voiceLinesDownloaded = (voices.prefetch() as? AppResult.Success)?.data ?: 0,
            recordingsUploaded = (recordings.uploadPending() as? AppResult.Success)?.data ?: 0,
        )
    }

    private suspend fun syncProfile(uid: String): Boolean {
        val local = profiles.get(uid)
        val merged = mergeProfile(local, remote.getProfile(uid)?.toEntity(clock.now())) ?: return false
        if (merged != local) profiles.upsert(merged)
        if (merged.sync.syncState == SyncState.SYNCED) return false
        markingFailures({ profiles.markFailed(uid, it) }) { remote.putProfile(uid, merged.toDoc()) }
        profiles.markSynced(uid, merged.sync.updatedAt, clock.now())
        return true
    }

    private suspend fun syncProgress(uid: String): Int {
        val server = remote.getAllProgress(uid).map { it.toEntity(uid, clock.now()) }.associateBy { it.letterId }
        val local = progress.all(uid).associateBy { it.letterId }
        val merged = (server.keys + local.keys).mapNotNull { mergeProgress(local[it], server[it]) }
        progress.upsertAll(merged.filter { it != local[it.letterId] })
        val toUpload = merged.filter { it.sync.syncState != SyncState.SYNCED }
        if (toUpload.isNotEmpty()) uploadProgress(uid, toUpload)
        return toUpload.size
    }

    private suspend fun uploadProgress(uid: String, rows: List<ProgressEntity>) {
        markingFailures({ progress.markFailed(uid, rows.map { it.letterId }, it) }) {
            remote.putProgress(uid, rows.map { it.toDoc() })
        }
        val now = clock.now()
        rows.forEach { progress.markSynced(uid, it.letterId, it.sync.updatedAt, now) }
    }

    private suspend fun uploadAttempts(uid: String): Int {
        var uploaded = 0
        while (true) {
            val batch = attempts.pending(uid, SyncConfig.MAX_BATCH_WRITES).ifEmpty { return uploaded }
            val ids = batch.map { it.attemptId }
            markingFailures({ attempts.markFailed(ids, it) }) { remote.putAttempts(uid, batch.map { it.toDoc() }) }
            attempts.markSynced(ids, clock.now())
            uploaded += batch.size
        }
    }

    /** Records the error on the rows, then rethrows so the whole pass reports a failure. */
    private suspend fun <T> markingFailures(onFailure: suspend (String?) -> Unit, block: suspend () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onFailure(e.message)
            throw e
        }
}

private fun syncError(error: Throwable): AppError = AppError.Network(error.message)
