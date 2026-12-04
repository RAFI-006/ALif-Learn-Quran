package com.alif.app.feature.splash.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.usecase.GetProfileUseCase
import com.alif.app.core.presentation.MviViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Shows the logo (already on screen from the system splash), reveals the wordmark, then routes:
 * learners who finished onboarding go Home, everyone else to sign in. Read from the phone only.
 */
class SplashViewModel(
    private val getProfile: GetProfileUseCase,
) : MviViewModel<SplashState, SplashIntent, SplashEffect>(SplashState()) {

    init {
        viewModelScope.launch { playIntro() }
    }

    override fun onIntent(intent: SplashIntent) = Unit

    private suspend fun playIntro() {
        delay(BRAND_REVEAL_DELAY_MS)
        setState { copy(isBrandVisible = true) }
        delay(BRAND_HOLD_MS)
        sendEffect(nextScreen())
    }

    private suspend fun nextScreen(): SplashEffect =
        if (getProfile().isOnboarded()) SplashEffect.OpenHome else SplashEffect.OpenSignIn

    private companion object {
        const val BRAND_REVEAL_DELAY_MS = 250L
        const val BRAND_HOLD_MS = 1_350L
    }
}

private fun AppResult<UserProfile>.isOnboarded() = this is AppResult.Success && data.onboarded
