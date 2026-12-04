package com.alif.app.core.data.sync

import com.alif.app.core.data.local.db.SyncColumns
import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.data.local.db.entity.ProgressEntity
import com.alif.app.core.domain.model.masteryOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProgressMergeTest {
    private fun row(
        status: String = "in_progress", bestP: Int = 0, bestH: Int = 0, attempts: Int = 0, pass: Int = 0, fail: Int = 0,
        unlocked: Long? = null, started: Long? = null, mastered: Long? = null, practiced: Long? = null,
        needsReview: Boolean = false, timeMs: Long = 0, lastP: Int? = null, state: SyncState = SyncState.SYNCED, updated: Long = 1,
    ) = ProgressEntity(
        uid = "u", letterId = "baa", chapterId = "ch1_alphabet", status = status, unlockedAt = unlocked, startedAt = started,
        masteredAt = mastered, bestPronunciationScore = bestP, bestHandwritingScore = bestH, lastPronunciationScore = lastP,
        overallScore = masteryOf(bestP, bestH),
        attemptsCount = attempts, passCount = pass, failCount = fail, needsReview = needsReview, timeSpentMs = timeMs,
        lastPracticedAt = practiced, sync = SyncColumns(syncState = state, updatedAt = updated),
    )

    private fun merge(local: ProgressEntity, server: ProgressEntity) = requireNotNull(mergeProgress(local, server))

    @Test fun bestScoresCountsAndTimeTakeTheMaximum() {
        val m = merge(row(bestP = 90, bestH = 40, attempts = 5, pass = 1, fail = 4, timeMs = 100),
                      row(bestP = 70, bestH = 85, attempts = 3, pass = 2, fail = 1, timeMs = 300))
        assertEquals(90, m.bestPronunciationScore)
        assertEquals(85, m.bestHandwritingScore)
        assertEquals(87, m.overallScore)
        assertEquals(5, m.attemptsCount)
        assertEquals(2, m.passCount)
        assertEquals(4, m.failCount)
        assertEquals(300, m.timeSpentMs)
    }

    @Test fun statusIsTheMoreAdvancedOne() {
        assertEquals("mastered", merge(row(status = "in_progress"), row(status = "mastered", mastered = 5)).status)
        assertEquals("mastered", merge(row(status = "mastered", mastered = 5), row(status = "unlocked")).status)
        assertEquals("in_progress", merge(row(status = "unlocked"), row(status = "in_progress")).status)
    }

    @Test fun firstDatesAreEarliestAndLastPracticedIsLatest() {
        val m = merge(row(unlocked = 10, started = 20, mastered = null, practiced = 50),
                      row(unlocked = 5, started = 30, mastered = 40, practiced = 45))
        assertEquals(5, m.unlockedAt)
        assertEquals(20, m.startedAt)
        assertEquals(40, m.masteredAt)
        assertEquals(50, m.lastPracticedAt)
    }

    @Test fun lastScoreComesFromTheSidePractisedMostRecently() {
        assertEquals(55, merge(row(lastP = 55, practiced = 9), row(lastP = 80, practiced = 3)).lastPronunciationScore)
    }

    @Test fun needsReviewFromEitherSide() {
        assertTrue(merge(row(needsReview = true, practiced = 10), row(practiced = 5)).needsReview)
        assertTrue(merge(row(practiced = 5), row(needsReview = true, practiced = 10)).needsReview)
        assertFalse(merge(row(), row()).needsReview)
    }

    @Test fun needsReviewIsClearedOnlyByMasteringAfterTheFlag() {
        val flagged = row(needsReview = true, practiced = 10)
        assertFalse(merge(flagged, row(status = "mastered", mastered = 20, practiced = 20)).needsReview)
        assertTrue(merge(flagged, row(status = "mastered", mastered = 8, practiced = 8)).needsReview)
    }

    @Test fun sameAsServerStaysSyncedDifferentBecomesPending() {
        val server = row(bestP = 90, updated = 7)
        assertEquals(SyncState.SYNCED, merge(row(bestP = 50, updated = 3), server).sync.syncState)
        val pending = merge(row(bestP = 95, state = SyncState.PENDING, updated = 9), server)
        assertEquals(SyncState.PENDING, pending.sync.syncState)
        assertEquals(9, pending.sync.updatedAt)
    }

    @Test fun missingSideReturnsTheOther() {
        val r = row()
        assertEquals(r, mergeProgress(r, null))
        assertEquals(r, mergeProgress(null, r))
        assertNull(mergeProgress(null, null))
    }
}
