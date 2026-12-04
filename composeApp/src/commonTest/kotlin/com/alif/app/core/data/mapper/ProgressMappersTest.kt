package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.data.local.db.entity.ProgressEntity
import com.alif.app.core.domain.model.LetterProgress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProgressMappersTest {
    private val now = TestRows.NOW
    private fun first(progress: LetterProgress) = (null as ProgressEntity?).updatedWith(progress, TestRows.UID, now)

    @Test fun firstTryCreatesAnInProgressRowKeyedByLetterId() {
        val row = first(LetterProgress("ب", pronunciationScore = 60, attempts = 1))
        assertEquals("baa", row.letterId)
        assertEquals("in_progress", row.status)
        assertEquals(now, row.unlockedAt)
        assertEquals(now, row.startedAt)
        assertNull(row.masteredAt)
        assertEquals(60, row.bestPronunciationScore)
        assertEquals(30, row.overallScore)
        assertEquals(SyncState.PENDING, row.sync.syncState)
    }

    @Test fun masteringKeepsTheFirstDatesAndStatusNeverGoesBack() {
        val started = first(LetterProgress("ب", 60, attempts = 1))
        val mastered = started.updatedWith(LetterProgress("ب", 90, 85, attempts = 2, mastered = true), TestRows.UID, now + 10)
        val later = mastered.updatedWith(LetterProgress("ب", 90, 85, attempts = 3), TestRows.UID, now + 20)
        assertEquals(now, mastered.startedAt)
        assertEquals(now + 10, later.masteredAt)
        assertEquals("mastered", later.status)
        assertEquals(now + 20, later.lastPracticedAt)
        assertEquals(now + 20, later.sync.updatedAt)
    }

    @Test fun toDomainTurnsZeroScoresIntoNotTriedYet() {
        val domain = first(LetterProgress("ب", handwritingScore = 70, attempts = 1)).toDomainOrNull()
        assertEquals(LetterProgress("ب", pronunciationScore = null, handwritingScore = 70, attempts = 1), domain)
    }

    @Test fun unknownLetterIdIsSkipped() = assertNull(first(LetterProgress("ب")).copy(letterId = "ch2_baa_fatha").toDomainOrNull())

    @Test fun entityToDocToEntityKeepsEveryField() {
        val row = first(LetterProgress("ب", 90, 85, attempts = 2, mastered = true))
        val synced = row.copy(sync = row.sync.copy(syncState = SyncState.SYNCED, syncedAt = now))
        assertEquals(synced, row.toDoc().toEntity(TestRows.UID, now))
        assertTrue(row.toDoc().syncedAt != null)
    }
}
