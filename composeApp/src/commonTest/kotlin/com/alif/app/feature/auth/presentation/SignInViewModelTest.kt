package com.alif.app.feature.auth.presentation

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.feature.auth.domain.SignInWithGoogleUseCase
import com.alif.app.testing.FakeAuthRepository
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
class SignInViewModelTest {
    private val auth = FakeAuthRepository()
    private val vm by lazy { SignInViewModel(SignInWithGoogleUseCase(auth)) }

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun runSignIn() = runTest {
        val effects = mutableListOf<SignInEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.toList(effects) }
        vm.onIntent(SignInIntent.TapGoogle)
        effectsSeen = effects.toList()
    }

    private var effectsSeen: List<SignInEffect> = emptyList()

    @Test fun successOpensWelcome() {
        runSignIn()
        assertEquals(listOf<SignInEffect>(SignInEffect.OpenWelcome), effectsSeen)
        assertFalse(vm.state.value.isSigningIn)
        assertFalse(vm.state.value.hasError)
        assertEquals(FakeAuthRepository.TEST_USER, auth.currentUser.value)
    }

    @Test fun closingTheAccountPickerIsNotAnError() {
        auth.nextSignIn = AppResult.Failure(AppError.Cancelled)
        runSignIn()
        assertTrue(effectsSeen.isEmpty())
        assertFalse(vm.state.value.hasError)
        assertFalse(vm.state.value.isSigningIn)
    }

    @Test fun failureShowsTheErrorAndStaysOnSignIn() {
        auth.nextSignIn = AppResult.Failure(AppError.Auth("network"))
        runSignIn()
        assertTrue(effectsSeen.isEmpty())
        assertTrue(vm.state.value.hasError)
    }

    @Test fun retryClearsTheError() {
        auth.nextSignIn = AppResult.Failure(AppError.Auth("network"))
        runSignIn()
        auth.nextSignIn = AppResult.Success(FakeAuthRepository.TEST_USER)
        runSignIn()
        assertFalse(vm.state.value.hasError)
        assertEquals(2, auth.signInCalls)
    }
}
