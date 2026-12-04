package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.domain.model.Attempt
import com.alif.app.core.domain.model.AttemptResult
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.core.domain.model.Teacher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AttemptMappersTest {
    private fun say(score: Float, passed: Boolean, soundedLike: String?) = Attempt(
        glyph = "ب", step = LessonStep.SAY, score = score, passed = passed, heard = "t aa", soundedLike = soundedLike,
        modelVersion = "alif-phoneme-1.1.0", scorerVersion = "alif-letter-1.1-family", createdAtMillis = TestRows.NOW,
        teacher = Teacher.KHURRAM, responseKeys = listOf("like_taa", "tip_baa", "fail_try_1"),
    )

    private fun entity(attempt: Attempt) = attempt.toEntity(TestRows.UID, "a-1", TestRows.device, TestRows.NOW)

    @Test fun sayAttemptUsesLetterIdsAndThePronunciationColumn() {
        val row = entity(say(42.4f, passed = false, soundedLike = "ت"))
        assertEquals("baa", row.letterId)
        assertEquals("ب", row.letterChar)
        assertEquals("ch1_alphabet", row.chapterId)
        assertEquals("say", row.step)
        assertEquals("fail", row.result)
        assertEquals(42, row.pronunciationScore)
        assertNull(row.handwritingScore)
        assertEquals("taa", row.soundedLikeLetterId)
        assertEquals("taa", row.heardLetterId)
        assertEquals("t aa", row.heardTokens)
        assertEquals("khurram", row.teacherId)
        assertEquals("Pixel 7", row.deviceModel)
        assertEquals(SyncState.PENDING, row.sync.syncState)
    }

    @Test fun passedAttemptHeardTheTargetLetter() {
        val row = entity(say(95f, passed = true, soundedLike = null))
        assertEquals("pass", row.result)
        assertEquals("baa", row.heardLetterId)
        assertNull(row.soundedLikeLetterId)
    }

    @Test fun writeAttemptUsesTheHandwritingColumn() {
        val row = entity(say(77.6f, passed = false, soundedLike = null).copy(step = LessonStep.WRITE, heard = ""))
        assertEquals(78, row.handwritingScore)
        assertNull(row.pronunciationScore)
        assertNull(row.heardTokens)
        assertNull(row.heardLetterId)
    }

    @Test fun entityToDocToEntityKeepsEveryField() {
        val local = entity(say(42f, passed = false, soundedLike = "ت"))
        val synced = local.copy(sync = local.sync.copy(syncState = SyncState.SYNCED, syncedAt = TestRows.NOW))
        assertEquals(synced, local.toDoc().toEntity(TestRows.UID, now = TestRows.NOW))
    }

    @Test fun docKeepsThePhoneMadeIdSoRetriesDoNotDuplicate() = assertEquals("a-1", entity(say(1f, false, null)).toDoc().attemptId)

    @Test fun unknownResultFromANewerAppMapsToUnknown() = assertEquals(AttemptResult.UNKNOWN, AttemptResult.fromId("brand_new"))
}
