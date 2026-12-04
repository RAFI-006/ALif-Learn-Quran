package com.alif.app.feature.chapter.domain

import com.alif.app.core.domain.model.ArabicLetter
import com.alif.app.core.domain.model.LetterProgress

/**
 * Where a letter stands in the grid. REVIEW = finished with the 3-tries rule ("we'll practise it
 * again later"): it doesn't block the next letter, but it isn't mastered yet.
 */
enum class TileState { MASTERED, REVIEW, CURRENT, LOCKED }

data class LetterTile(val letter: ArabicLetter, val state: TileState) {
    val isOpenable: Boolean get() = state != TileState.LOCKED
}

/** Everything the chapter screen shows, built from local progress. */
data class ChapterOverview(
    val tiles: List<LetterTile>,
    /** The letter to learn next; null once every letter is mastered or set for review. */
    val current: ArabicLetter?,
    val currentProgress: LetterProgress?,
    val masteredCount: Int,
    val streakDays: Int,
    val attemptCount: Int,
)
