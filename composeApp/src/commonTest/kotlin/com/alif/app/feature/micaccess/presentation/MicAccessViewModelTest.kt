package com.alif.app.feature.micaccess.presentation

import com.alif.app.core.domain.usecase.HasMicAccessUseCase
import com.alif.app.core.domain.usecase.OpenMicSettingsUseCase
import com.alif.app.core.domain.usecase.RequestMicAccessUseCase
import com.alif.app.core.platform.MicAccess
import com.alif.app.testing.FakeMicPermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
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
class MicAccessViewModelTest {
    private val mic = FakeMicPermission(granted = false)

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = MicAccessViewModel(
        glyph = ALIF,
        hasMicAccess = HasMicAccessUseCase(mic),
        requestMicAccess = RequestMicAccessUseCase(mic),
        openMicSettings = OpenMicSettingsUseCase(mic),
    )

    private fun TestScope.effectsOf(vm: MicAccessViewModel): List<MicAccessEffect> {
        val effects = mutableListOf<MicAccessEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.collect { effects += it } }
        return effects
    }

    @Test fun allowingTheMicOpensTheLesson() = runTest {
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.onIntent(MicAccessIntent.TapAllow)
        assertEquals(listOf<MicAccessEffect>(MicAccessEffect.BackToLesson), effects)
    }

    @Test fun refusingStaysAndExplains() = runTest {
        mic.nextAnswer = MicAccess.DENIED
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.onIntent(MicAccessIntent.TapAllow)
        assertTrue(vm.state.value.isDenied)
        assertFalse(vm.state.value.isAsking)
        assertTrue(effects.isEmpty())
    }

    @Test fun onceBlockedTheButtonOpensSettings() = runTest {
        mic.nextAnswer = MicAccess.BLOCKED
        val vm = viewModel()
        vm.onIntent(MicAccessIntent.TapAllow)
        assertTrue(vm.state.value.isBlocked)

        vm.onIntent(MicAccessIntent.TapAllow)
        assertEquals(1, mic.requests)
        assertEquals(1, mic.settingsOpened)
    }

    @Test fun comingBackWithTheMicOnOpensTheLessonOnce() = runTest {
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.onIntent(MicAccessIntent.ReturnToScreen)
        assertTrue(effects.isEmpty())

        mic.granted = true
        vm.onIntent(MicAccessIntent.ReturnToScreen)
        vm.onIntent(MicAccessIntent.ReturnToScreen)
        assertEquals(listOf<MicAccessEffect>(MicAccessEffect.BackToLesson), effects)
    }

    @Test fun skippingOpensTheLessonWithoutAsking() = runTest {
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.onIntent(MicAccessIntent.TapSkip)
        assertEquals(0, mic.requests)
        assertEquals(listOf<MicAccessEffect>(MicAccessEffect.BackToLesson), effects)
    }

    @Test fun backGoesBack() = runTest {
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.onIntent(MicAccessIntent.TapBack)
        assertEquals(listOf<MicAccessEffect>(MicAccessEffect.GoBack), effects)
    }

    private companion object {
        const val ALIF = "ا"
    }
}
