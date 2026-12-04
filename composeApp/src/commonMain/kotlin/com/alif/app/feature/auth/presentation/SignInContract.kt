package com.alif.app.feature.auth.presentation

import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState

/** [hasError] = the last try failed (closing the account picker is not an error). */
data class SignInState(
    val isSigningIn: Boolean = false,
    val hasError: Boolean = false,
) : UiState

sealed interface SignInIntent : UiIntent {
    data object TapGoogle : SignInIntent
    data object TapTerms : SignInIntent
    data object TapPrivacy : SignInIntent
}

sealed interface SignInEffect : UiEffect {
    data object OpenWelcome : SignInEffect
}
