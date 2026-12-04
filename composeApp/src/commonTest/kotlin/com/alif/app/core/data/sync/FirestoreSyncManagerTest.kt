package com.alif.app.core.data.sync

import com.alif.app.core.common.AppResult
import com.alif.app.core.common.Clock
import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.data.mapper.TestRows
import com.alif.app.core.data.mapper.toDoc
import com.alif.app.core.data.mapper.toEntity
import com.alif.app.core.data.mapper.updatedWith
import com.alif.app.core.data.session.LOCAL_UID
import com.alif.app.core.domain.model.Attempt
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.core.sync.ContentSync
import com.alif.app.core.sync.VoicePrefetch
import com.alif.app.core.sync.RecordingUpload
import com.alif.app.core.sync.SyncReport
import com.alif.app.testing.FakeAttemptDao
import com.alif.app.testing.FakeProfileDao
import com.alif.app.testing.FakeProgressDao
import com.alif.app.testing.FakeUserIdProvider
import com.alif.app.testing.FakeUserRemote
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class FirestoreSyncManagerTest {
    private val uid = TestRows.UID
    private val now = TestRows.NOW
    private val remote = FakeUserRemote()
    private val profiles = FakeProfileDao()
    private val progress = FakeProgressDao()
    private val attempts = FakeAttemptDao()

    private fun manager(user: String = uid) =
        FirestoreSyncManager(FakeUserIdProvider(user), remote, profiles, progress, attempts, ContentSync { AppResult.Success(Unit) }, VoicePrefetch { AppResult.Success(0) }, RecordingUpload { AppResult.Success(0) }, Clock { now })

    private suspend fun addAttempts(count: Int) = (1..count).forEach { i ->
        val attempt = Attempt("ب", LessonStep.SAY, 50f, false, "t aa", "ت", "m", "s", createdAtMillis = now + i)
        attempts.insert(attempt.toEntity(uid, "a-$i", TestRows.device, now))
    }

    @Test fun signedOutDoesNothing() = runTest {
        addAttempts(2)
        assertEquals(AppResult.Success(SyncReport.SKIPPED), manager(LOCAL_UID).syncNow())
        assertEquals(0, remote.calls)
    }

    @Test fun uploadsPendingAttemptsAndMarksThemSynced() = runTest {
        addAttempts(3)
        val report = assertIs<AppResult.Success<SyncReport>>(manager().syncNow()).data
        assertEquals(3, report.attemptsUploaded)
        assertEquals(setOf("a-1", "a-2", "a-3"), remote.attempts.getValue(uid).keys)
        assertTrue(attempts.rows.value.values.all { it.sync.syncState == SyncState.SYNCED })
    }

    @Test fun attemptUploadIsIdempotentAfterACrash() = runTest {
        addAttempts(3)
        attempts.loseNextMarkSynced = true
        assertIs<AppResult.Failure>(manager().syncNow())
        assertIs<AppResult.Success<SyncReport>>(manager().syncNow())
        assertEquals(3, remote.attempts.getValue(uid).size)
        assertEquals(6, remote.attemptWrites)
        assertEquals(0, attempts.pending(uid, 10).size)
    }

    @Test fun failedUploadMarksRowsFailedAndCountsTheTry() = runTest {
        addAttempts(2)
        remote.failWrites = true
        assertIs<AppResult.Failure>(manager().syncNow())
        assertTrue(attempts.rows.value.values.all { it.sync.syncState == SyncState.FAILED && it.sync.syncAttempts == 1 })
    }

    @Test fun freshPhoneRestoresProfileAndProgressFromTheServer() = runTest {
        remote.profiles[uid] = TestRows.profile.toDoc()
        val serverRow = null.updatedWith(LetterProgress("ب", 90, 85, attempts = 2, mastered = true), uid, now)
        remote.progress[uid] = mutableMapOf("baa" to serverRow.toDoc())
        val report = assertIs<AppResult.Success<SyncReport>>(manager().syncNow()).data
        assertTrue(report.restoredProfile)
        assertEquals(0, report.progressUploaded)
        assertEquals(TestRows.profile.teacherId, profiles.get(uid)?.teacherId)
        assertEquals("mastered", progress.get(uid, "baa")?.status)
        assertEquals(SyncState.SYNCED, progress.get(uid, "baa")?.sync?.syncState)
    }

    @Test fun progressUploadMergesWithTheServerInsteadOfOverwriting() = runTest {
        val server = null.updatedWith(LetterProgress("ب", pronunciationScore = 95, attempts = 4), uid, now - 100)
        remote.progress[uid] = mutableMapOf("baa" to server.toDoc())
        progress.upsert(null.updatedWith(LetterProgress("ب", handwritingScore = 80, attempts = 1), uid, now))
        val report = assertIs<AppResult.Success<SyncReport>>(manager().syncNow()).data
        assertEquals(1, report.progressUploaded)
        val uploaded = remote.progress.getValue(uid).getValue("baa").toEntity(uid, now)
        assertEquals(95, uploaded.bestPronunciationScore)
        assertEquals(80, uploaded.bestHandwritingScore)
        assertEquals(4, uploaded.attemptsCount)
        assertEquals(SyncState.SYNCED, progress.get(uid, "baa")?.sync?.syncState)
    }
}
