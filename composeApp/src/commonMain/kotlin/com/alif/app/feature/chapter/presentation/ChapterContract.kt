package com.alif.app.feature.chapter.presentation

import com.alif.app.core.common.AppConfig
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.domain.model.ArabicLetter
import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState
import com.alif.app.feature.chapter.domain.LetterTile

/** What the hero card's button does. */
enum class HeroAction { START, CONTINUE, REVIEW }

/** The teaching note under the grid, chosen for the hero letter. */
enum class ChapterNote { CHANGES_SHAPE, JOINS_RIGHT_ONLY }

/** Chapter 1 detail (Stitch: ALIF - Chapter 1 Detail). */
data class ChapterState(
    val tiles: List<LetterTile> = emptyList(),
    val heroLetter: ArabicLetter = Alphabet.letters.first(),
    val heroAction: HeroAction = HeroAction.START,
    val heroMastery: Int = 0,
    val unlockThreshold: Int = AppConfig.UNLOCK_THRESHOLD,
    val masteredCount: Int = 0,
    val letterCount: Int = Alphabet.letters.size,
    val streakDays: Int = 0,
    val attemptCount: Int = 0,
    val note: ChapterNote = ChapterNote.JOINS_RIGHT_ONLY,
) : UiState {
    /** Mastery bar fill, 0..1. */
    val heroMasteryFraction: Float get() = heroMastery / PERCENT

    /** Where the gold "80% required" tick sits on the bar, 0..1. */
    val unlockFraction: Float get() = unlockThreshold / PERCENT
}

private const val PERCENT = 100f

sealed interface ChapterIntent : UiIntent {
    data object TapBack : ChapterIntent
    data object TapInfo : ChapterIntent
    data object TapHeroLesson : ChapterIntent
    data class TapLetter(val glyph: String) : ChapterIntent
    data object TapProgress : ChapterIntent
}

sealed interface ChapterEffect : UiEffect {
    data object GoBack : ChapterEffect
    data class OpenLesson(val glyph: String) : ChapterEffect

    /** The listening model isn't on the phone yet: the one-time setup comes before the lesson. */
    data class OpenVoiceSetup(val glyph: String) : ChapterEffect
}
