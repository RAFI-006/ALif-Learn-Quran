package com.alif.app.core.data.repository

import com.alif.app.core.common.AppResult
import com.alif.app.core.data.recording.RecordingFiles
import com.alif.app.core.data.session.LOCAL_UID
import com.alif.app.core.domain.model.AttemptResult
import com.alif.app.core.domain.model.ScoringMode
import com.alif.app.core.domain.model.VoiceRecording
import com.alif.app.testing.FakeRecordingRemote
import com.alif.app.testing.FakeSyncScheduler
import com.alif.app.testing.FakeUserIdProvider
import com.alif.app.testing.TestDispatchers
import com.alif.app.testing.recordingConfig
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RecordingRepositoryImplTest {
    private val fs = FakeFileSystem()
    private val files = RecordingFiles("/app/recordings".toPath())
    private val remote = FakeRecordingRemote()
    private val sync = FakeSyncScheduler()
    private val recording = VoiceRecording("att-1", "ب", ScoringMode.NAME, AttemptResult.PASS, FloatArray(160) { 0.1f })
    private val local = files.file(UID, "baa", "name", "pass", "att-1")

    private fun repo(uid: String = UID, uploadVoiceRecordings: Boolean? = true, dispatcher: TestDispatcher) =
        RecordingRepositoryImpl(
            FakeUserIdProvider(uid), recordingConfig(uploadVoiceRecordings), files, fs, remote, sync, TestDispatchers(dispatcher),
        )

    @Test fun saveWritesTheWavUnderTheAttemptNameAndAsksForASync() = runTest {
        val repo = repo(dispatcher = StandardTestDispatcher(testScheduler))
        assertIs<AppResult.Success<Unit>>(repo.save(recording))
        assertEquals(44L + 160 * 2, fs.metadata(local).size)
        assertEquals(1, sync.requests)
    }

    @Test fun signedOutSavesNothing() = runTest {
        repo(uid = LOCAL_UID, dispatcher = StandardTestDispatcher(testScheduler)).save(recording)
        assertFalse(fs.exists(files.folder(LOCAL_UID)))
        assertEquals(0, sync.requests)
    }

    @Test fun uploadSendsEachFileToStorageThenDeletesIt() = runTest {
        val repo = repo(dispatcher = StandardTestDispatcher(testScheduler))
        repo.save(recording)
        assertEquals(AppResult.Success(1), repo.uploadPending())
        assertEquals(setOf("recordings/$UID/baa_name_pass_att-1.wav"), remote.uploads.keys)
        assertEquals(44 + 160 * 2, remote.uploads.values.single().size)
        assertFalse(fs.exists(local))
    }

    @Test fun failedUploadKeepsTheFileForTheNextPass() = runTest {
        val repo = repo(dispatcher = StandardTestDispatcher(testScheduler))
        repo.save(recording)
        remote.failing = true
        assertIs<AppResult.Failure>(repo.uploadPending())
        assertTrue(fs.exists(local))
        remote.failing = false
        assertEquals(AppResult.Success(1), repo.uploadPending())
    }

    @Test fun flagOffUploadsNothingAndDropsWaitingFiles() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        repo(dispatcher = dispatcher).save(recording)
        assertEquals(AppResult.Success(0), repo(uploadVoiceRecordings = false, dispatcher = dispatcher).uploadPending())
        assertTrue(remote.uploads.isEmpty())
        assertFalse(fs.exists(local))
    }

    @Test fun nothingWaitingIsNotAnError() = runTest {
        assertEquals(AppResult.Success(0), repo(dispatcher = StandardTestDispatcher(testScheduler)).uploadPending())
    }

    private companion object {
        const val UID = "user-1"
    }
}
