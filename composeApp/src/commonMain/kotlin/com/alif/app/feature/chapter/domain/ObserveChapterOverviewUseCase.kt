package com.alif.app.feature.chapter.domain

import com.alif.app.core.common.toLocalEpochDay
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.domain.model.ArabicLetter
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.core.domain.repository.ProgressRepository
import com.alif.app.core.platform.currentTimeMillis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Chapter 1 at a glance. The next letter opens once every letter before it is mastered (80% rule)
 * or was set aside for review with the 3-tries rule.
 */
class ObserveChapterOverviewUseCase(
    private val progress: ProgressRepository,
    private val nowMillis: () -> Long = ::currentTimeMillis,
) {
    operator fun invoke(): Flow<ChapterOverview> =
        combine(progress.observeAll(), progress.observeAttemptTimes(), ::overview)

    private fun overview(saved: List<LetterProgress>, attemptTimes: List<Long>): ChapterOverview {
        val byGlyph = saved.associateBy { it.glyph }
        val current = Alphabet.letters.firstOrNull { byGlyph[it.glyph].isOpen().not() }
        return ChapterOverview(
            tiles = Alphabet.letters.map { LetterTile(it, tileState(it, byGlyph[it.glyph], current)) },
            current = current,
            currentProgress = current?.let { byGlyph[it.glyph] },
            masteredCount = saved.count { it.mastered },
            streakDays = practiceStreak(attemptTimes.map { it.toLocalEpochDay() }.toSet(), nowMillis().toLocalEpochDay()),
            attemptCount = attemptTimes.size,
        )
    }

    private fun tileState(letter: ArabicLetter, saved: LetterProgress?, current: ArabicLetter?): TileState = when {
        saved?.mastered == true -> TileState.MASTERED
        saved?.needsReview == true -> TileState.REVIEW
        letter == current -> TileState.CURRENT
        else -> TileState.LOCKED
    }

    /** Done enough to open the letter after it. */
    private fun LetterProgress?.isOpen(): Boolean = this != null && (mastered || needsReview)
}
