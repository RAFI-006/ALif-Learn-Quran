package com.alif.app.feature.splash.presentation

import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState

data class SplashState(val isBrandVisible: Boolean = false) : UiState

/** The splash has no user actions. */
sealed interface SplashIntent : UiIntent

sealed interface SplashEffect : UiEffect {
    data object OpenSignIn : SplashEffect
    data object OpenHome : SplashEffect
}
