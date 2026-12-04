package com.alif.app.feature.lesson.domain

import com.alif.app.core.common.AppScope
import com.alif.app.core.domain.model.AttemptResult
import com.alif.app.core.domain.model.ScoringMode
import com.alif.app.core.domain.model.VoiceRecording
import com.alif.app.testing.FakeRecordingRepository
import com.alif.app.testing.TestDispatchers
import com.alif.app.testing.recordingConfig
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SaveRecordingUseCaseTest {
    private val recordings = FakeRecordingRepository()
    private val recording = VoiceRecording("att-1", "ب", ScoringMode.NAME, AttemptResult.FAIL, FloatArray(4))

    private fun saveWith(flag: Boolean?) = runTest {
        val scope = AppScope(TestDispatchers(UnconfinedTestDispatcher(testScheduler)))
        SaveRecordingUseCase(recordingConfig(flag), recordings, scope)(recording)
    }

    @Test fun betaFlagOnSavesTheRecording() {
        saveWith(true)
        assertEquals(listOf("att-1"), recordings.saved.map { it.attemptId })
    }

    @Test fun flagOffSavesNothing() {
        saveWith(false)
        assertEquals(0, recordings.saved.size)
    }

    @Test fun missingFlagSavesNothing() {
        saveWith(null)
        assertEquals(0, recordings.saved.size)
    }
}
