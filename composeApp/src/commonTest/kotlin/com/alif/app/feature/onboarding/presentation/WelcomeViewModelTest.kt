package com.alif.app.feature.onboarding.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class WelcomeViewModelTest {
    private val vm by lazy { WelcomeViewModel() }

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun collectEffects(vararg intents: WelcomeIntent): List<WelcomeEffect> {
        val effects = mutableListOf<WelcomeEffect>()
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.toList(effects) }
            intents.forEach(vm::onIntent)
        }
        return effects
    }

    @Test fun startsOnTheFirstOfThreePages() {
        assertEquals(WelcomePage.entries, vm.state.value.pages)
        assertEquals(0, vm.state.value.currentPage)
        assertFalse(vm.state.value.isLastPage)
    }

    @Test fun nextMovesThroughThePagesWithoutLeaving() {
        val effects = collectEffects(WelcomeIntent.TapNext, WelcomeIntent.TapNext)
        assertEquals(2, vm.state.value.currentPage)
        assertTrue(vm.state.value.isLastPage)
        assertTrue(effects.isEmpty())
    }

    @Test fun nextOnTheLastPageOpensLanguage() {
        val effects = collectEffects(WelcomeIntent.TapNext, WelcomeIntent.TapNext, WelcomeIntent.TapNext)
        assertEquals(listOf<WelcomeEffect>(WelcomeEffect.OpenLanguage), effects)
        assertEquals(2, vm.state.value.currentPage)
    }

    @Test fun swipingBackLeavesTheLastPage() {
        collectEffects(WelcomeIntent.SwipeToPage(2), WelcomeIntent.SwipeToPage(1))
        assertEquals(1, vm.state.value.currentPage)
        assertFalse(vm.state.value.isLastPage)
    }

    @Test fun swipeOutsideThePagesIsClamped() {
        collectEffects(WelcomeIntent.SwipeToPage(7))
        assertEquals(2, vm.state.value.currentPage)
        assertTrue(vm.state.value.isLastPage)
    }
}
