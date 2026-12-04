package com.alif.app.feature.onboarding.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.onSuccess
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.usecase.GetProfileUseCase
import com.alif.app.core.presentation.MviViewModel
import com.alif.app.feature.onboarding.domain.CompleteOnboardingUseCase
import kotlinx.coroutines.launch

/** Step 3: age group. Continue saves it on the phone and finishes onboarding. */
class AgeViewModel(
    private val getProfile: GetProfileUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase,
) : MviViewModel<AgeState, AgeIntent, AgeEffect>(AgeState()) {

    init {
        viewModelScope.launch { restoreSavedChoice() }
    }

    override fun onIntent(intent: AgeIntent) = when (intent) {
        is AgeIntent.SelectAge -> selectAge(intent.ageGroup)
        AgeIntent.TapContinue -> saveAndContinue()
        AgeIntent.TapBack -> goBack()
    }

    private suspend fun restoreSavedChoice() {
        getProfile().onSuccess(::showSavedChoice)
    }

    private fun showSavedChoice(profile: UserProfile) {
        if (currentState.selected == null) setState { restored(profile.ageGroup) }
    }

    private fun selectAge(ageGroup: AgeGroup) =
        setState { copy(selected = ageGroup, hasSaveError = false) }

    private fun saveAndContinue() {
        if (!currentState.canContinue) return
        viewModelScope.launch { finishOnboarding() }
    }

    private suspend fun finishOnboarding() {
        setState { copy(isSaving = true, hasSaveError = false) }
        val result = completeOnboarding(currentState.selected)
        setState { copy(isSaving = false, hasSaveError = result is AppResult.Failure) }
        result.onSuccess { sendEffect(AgeEffect.OpenHome) }
    }

    private fun goBack() = sendEffect(AgeEffect.GoBack)
}

/** An old "prefer not to say" answer has no tile, so it restores as no selection. */
private fun AgeState.restored(saved: AgeGroup?) = copy(selected = saved?.takeIf { it in ages })
