package com.alif.app.feature.chapter.domain

import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.testing.FakeProgressRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ObserveChapterOverviewUseCaseTest {
    private val alif = Alphabet.letters[0]
    private val baa = Alphabet.letters[1]

    private suspend fun overview(vararg saved: LetterProgress, times: List<Long> = emptyList()): ChapterOverview =
        ObserveChapterOverviewUseCase(FakeProgressRepository(saved.toList(), times)) { NOW }().first()

    @Test fun newLearnerStartsAtAlifWithEverythingElseLocked() = runTest {
        val o = overview()
        assertEquals(alif, o.current)
        assertEquals(TileState.CURRENT, o.tiles[0].state)
        assertEquals(27, o.tiles.count { it.state == TileState.LOCKED })
    }

    @Test fun masteredLetterOpensTheNext() = runTest {
        val o = overview(LetterProgress(alif.glyph, 90, 85, attempts = 1, mastered = true))
        assertEquals(TileState.MASTERED, o.tiles[0].state)
        assertEquals(TileState.CURRENT, o.tiles[1].state)
        assertEquals(baa, o.current)
        assertEquals(1, o.masteredCount)
    }

    @Test fun letterSetAsideWithTheThreeTriesRuleAlsoOpensTheNext() = runTest {
        val o = overview(LetterProgress(alif.glyph, 60, 75, attempts = 1, needsReview = true))
        assertEquals(TileState.REVIEW, o.tiles[0].state)
        assertEquals(baa, o.current)
        assertEquals(0, o.masteredCount)
    }

    @Test fun startedButNotPassedLetterStaysCurrent() = runTest {
        val o = overview(LetterProgress(alif.glyph, 70, null, attempts = 1))
        assertEquals(alif, o.current)
        assertEquals(35, o.currentProgress?.masteryPercent)
    }

    @Test fun everyLetterDoneMeansNoCurrentLetter() = runTest {
        val o = overview(*Alphabet.letters.map { LetterProgress(it.glyph, 90, 90, mastered = true) }.toTypedArray())
        assertNull(o.current)
    }

    @Test fun streakAndAttemptsComeFromAttemptTimes() = runTest {
        val o = overview(times = listOf(NOW, NOW - DAY, NOW - DAY, NOW - 3 * DAY))
        assertEquals(2, o.streakDays)
        assertEquals(4, o.attemptCount)
    }

    private companion object {
        const val NOW = 1_764_300_000_000L
        const val DAY = 86_400_000L
    }
}
