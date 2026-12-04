package com.alif.app.feature.lesson.presentation

import com.alif.app.feature.lesson.domain.GlyphMask
import com.alif.app.feature.lesson.domain.ScoreHandwritingUseCase
import com.alif.app.feature.lesson.domain.StrokePoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class WritingViewModelTest {
    private val bar = GlyphMask(SIZE, SIZE, BooleanArray(SIZE * SIZE) { i -> i % SIZE in 30..33 && i / SIZE in 10..54 })
    private val top = StrokePoint(0.49f, 0.16f)
    private val bottom = StrokePoint(0.49f, 0.84f)

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = WritingViewModel("ا", ScoreHandwritingUseCase())

    @Test fun strokesGrowUndoAndClear() {
        val vm = viewModel()
        vm.onIntent(WritingIntent.StartStroke(top))
        vm.onIntent(WritingIntent.ExtendStroke(bottom))
        vm.onIntent(WritingIntent.StartStroke(top))
        assertEquals(listOf(listOf(top, bottom), listOf(top)), vm.state.value.strokes)
        vm.onIntent(WritingIntent.Undo)
        assertEquals(1, vm.state.value.strokes.size)
        vm.onIntent(WritingIntent.Clear)
        assertFalse(vm.state.value.canUndo)
    }

    @Test fun checkingWaitsForTheGuide() {
        val vm = viewModel()
        vm.onIntent(WritingIntent.StartStroke(top))
        assertFalse(vm.state.value.canCheck)
        vm.onIntent(WritingIntent.GuideReady(bar))
        assertTrue(vm.state.value.canCheck)
    }

    @Test fun checkReportsTheScoreAndClearsTheCanvas() = runTest {
        val vm = viewModel()
        vm.onIntent(WritingIntent.GuideReady(bar))
        vm.onIntent(WritingIntent.StartStroke(top))
        vm.onIntent(WritingIntent.ExtendStroke(bottom))
        vm.onIntent(WritingIntent.Check)
        val effect = assertIs<WritingEffect.Checked>(vm.effects.first())
        assertTrue(effect.score >= 90, "was ${effect.score}")
        assertTrue(vm.state.value.strokes.isEmpty())
    }

    @Test fun showMeDarkensTheGuideForAMoment() = runTest {
        val vm = viewModel()
        vm.onIntent(WritingIntent.ShowMe)
        assertTrue(vm.state.value.isDemoing)
        assertEquals(WritingEffect.DemoStarted, vm.effects.first())
        advanceUntilIdle()
        assertFalse(vm.state.value.isDemoing)
    }

    private companion object {
        const val SIZE = 64
    }
}
