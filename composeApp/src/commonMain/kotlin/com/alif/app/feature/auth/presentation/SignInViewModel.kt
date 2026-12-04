package com.alif.app.feature.auth.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.feature.auth.domain.SignInWithGoogleUseCase
import kotlinx.coroutines.launch

import com.alif.app.core.presentation.MviViewModel

/** Sign in with Google (Firebase Auth). On success the learner moves on to Welcome. */
class SignInViewModel(
    private val signInWithGoogle: SignInWithGoogleUseCase,
) : MviViewModel<SignInState, SignInIntent, SignInEffect>(SignInState()) {

    override fun onIntent(intent: SignInIntent) = when (intent) {
        SignInIntent.TapGoogle -> continueWithGoogle()
        SignInIntent.TapTerms -> openTerms()
        SignInIntent.TapPrivacy -> openPrivacyPolicy()
    }

    private fun continueWithGoogle() {
        if (currentState.isSigningIn) return
        viewModelScope.launch { signIn() }
    }

    private suspend fun signIn() {
        setState { copy(isSigningIn = true, hasError = false) }
        when (val result = signInWithGoogle()) {
            is AppResult.Success -> finishSignIn()
            is AppResult.Failure -> showFailure(result.error)
        }
    }

    // TODO: Phase 8 — returning users (users/{uid} exists) go to "Restoring your progress…" instead of Welcome.
    private fun finishSignIn() {
        setState { copy(isSigningIn = false) }
        sendEffect(SignInEffect.OpenWelcome)
    }

    private fun showFailure(error: AppError) =
        setState { copy(isSigningIn = false, hasError = error != AppError.Cancelled) }

    // TODO: open the Terms page once its URL exists.
    private fun openTerms() = Unit

    // TODO: open the Privacy Policy once its URL exists.
    private fun openPrivacyPolicy() = Unit
}
