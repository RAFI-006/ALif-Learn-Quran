package com.alif.app.feature.chapter.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.presentation.MviViewModel
import com.alif.app.feature.chapter.domain.ChapterOverview
import com.alif.app.feature.chapter.domain.IsVoiceReadyUseCase
import com.alif.app.feature.chapter.domain.ObserveChapterOverviewUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/** Chapter 1: the next letter to learn, study stats and the 28-letter grid. */
class ChapterViewModel(
    observeOverview: ObserveChapterOverviewUseCase,
    private val isVoiceReady: IsVoiceReadyUseCase,
) : MviViewModel<ChapterState, ChapterIntent, ChapterEffect>(ChapterState()) {

    /** The ready check of a tapped letter; a second tap meanwhile is ignored. */
    private var opening: Job? = null

    init {
        observeOverview().onEach(::showOverview).launchIn(viewModelScope)
    }

    override fun onIntent(intent: ChapterIntent) = when (intent) {
        ChapterIntent.TapBack -> sendEffect(ChapterEffect.GoBack)
        ChapterIntent.TapInfo -> showAlphabetInfo()
        ChapterIntent.TapHeroLesson -> openLesson(currentState.heroLetter.glyph)
        is ChapterIntent.TapLetter -> openLetter(intent.glyph)
        ChapterIntent.TapProgress -> openProgress()
    }

    private fun showOverview(overview: ChapterOverview) = setState {
        val hero = overview.current ?: Alphabet.letters.last()
        copy(
            tiles = overview.tiles,
            heroLetter = hero,
            heroAction = overview.heroAction(),
            heroMastery = overview.currentProgress?.masteryPercent ?: 0,
            masteredCount = overview.masteredCount,
            streakDays = overview.streakDays,
            attemptCount = overview.attemptCount,
            note = if (Alphabet.joinsNext(hero.glyph)) ChapterNote.CHANGES_SHAPE else ChapterNote.JOINS_RIGHT_ONLY,
        )
    }

    private fun ChapterOverview.heroAction(): HeroAction = when {
        current == null -> HeroAction.REVIEW
        (currentProgress?.masteryPercent ?: 0) > 0 -> HeroAction.CONTINUE
        else -> HeroAction.START
    }

    private fun openLetter(glyph: String) {
        val tile = currentState.tiles.firstOrNull { it.letter.glyph == glyph } ?: return
        if (tile.isOpenable) openLesson(glyph)
    }

    /** Saying needs the listening model: without it, the one-time setup comes before the lesson. */
    private fun openLesson(glyph: String) {
        if (opening?.isActive == true) return
        opening = viewModelScope.launch { sendEffect(lessonOrSetup(glyph)) }
    }

    private suspend fun lessonOrSetup(glyph: String): ChapterEffect =
        if (isVoiceReady()) ChapterEffect.OpenLesson(glyph) else ChapterEffect.OpenVoiceSetup(glyph)

    // TODO: explain right-to-left reading and the 28 letters in a sheet once it is designed.
    private fun showAlphabetInfo() = Unit

    // TODO: open the Progress screen once it is designed.
    private fun openProgress() = Unit
}
