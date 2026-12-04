package com.alif.app.feature.chapter.presentation

import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.feature.chapter.domain.IsVoiceReadyUseCase
import com.alif.app.feature.chapter.domain.ObserveChapterOverviewUseCase
import com.alif.app.ml.model.ModelState
import com.alif.app.testing.FakeModelRepository
import com.alif.app.testing.FakeProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ChapterViewModelTest {
    private val alif = Alphabet.letters[0]
    private val baa = Alphabet.letters[1]
    private val models = FakeModelRepository()

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(vararg saved: LetterProgress) =
        ChapterViewModel(ObserveChapterOverviewUseCase(FakeProgressRepository(saved.toList())) { 0L }, IsVoiceReadyUseCase(models))

    @Test fun heroShowsTheNextLetterToLearn() {
        val vm = viewModel(LetterProgress(alif.glyph, 95, 90, attempts = 1, mastered = true))
        val state = vm.state.value
        assertEquals(baa, state.heroLetter)
        assertEquals(HeroAction.START, state.heroAction)
        assertEquals(1, state.masteredCount)
        assertEquals(ChapterNote.CHANGES_SHAPE, state.note)
    }

    @Test fun startedLetterOffersToContinueWithItsMastery() {
        val state = viewModel(LetterProgress(alif.glyph, 80, 44, attempts = 1)).state.value
        assertEquals(alif, state.heroLetter)
        assertEquals(HeroAction.CONTINUE, state.heroAction)
        assertEquals(62, state.heroMastery)
        assertEquals(ChapterNote.JOINS_RIGHT_ONLY, state.note)
    }

    @Test fun lockedLettersDontOpenButTheCurrentOneDoes() = runTest {
        val vm = viewModel()
        vm.onIntent(ChapterIntent.TapLetter(baa.glyph))
        vm.onIntent(ChapterIntent.TapLetter(alif.glyph))
        assertEquals(ChapterEffect.OpenLesson(alif.glyph), vm.effects.first())
    }

    @Test fun withoutTheListeningModelTheVoiceSetupComesFirst() = runTest {
        models.state.value = ModelState.NotInstalled
        models.holdDownload = true
        val vm = viewModel()
        vm.onIntent(ChapterIntent.TapHeroLesson)
        assertEquals(ChapterEffect.OpenVoiceSetup(alif.glyph), vm.effects.first())
        assertEquals(listOf(false), models.ensureCalls)
    }

    @Test fun backGoesBack() = runTest {
        val vm = viewModel()
        vm.onIntent(ChapterIntent.TapBack)
        assertEquals(ChapterEffect.GoBack, vm.effects.first())
    }
}
