package com.alif.app.feature.onboarding.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.onSuccess
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.usecase.GetProfileUseCase
import com.alif.app.core.presentation.MviViewModel
import com.alif.app.core.domain.usecase.SaveAddressAsUseCase
import kotlinx.coroutines.launch

/** Step 2: how Noor addresses the learner (female / male / neutral). Saved on the phone on Continue. */
class GenderViewModel(
    private val getProfile: GetProfileUseCase,
    private val saveAddressAs: SaveAddressAsUseCase,
) : MviViewModel<GenderState, GenderIntent, GenderEffect>(GenderState()) {

    init {
        viewModelScope.launch { restoreSavedChoice() }
    }

    override fun onIntent(intent: GenderIntent) = when (intent) {
        is GenderIntent.SelectAddress -> selectAddress(intent.addressAs)
        GenderIntent.TapContinue -> saveAndContinue()
        GenderIntent.TapBack -> goBack()
    }

    private suspend fun restoreSavedChoice() {
        getProfile().onSuccess(::showSavedChoice)
    }

    private fun showSavedChoice(profile: UserProfile) {
        if (currentState.selected == null) setState { copy(selected = profile.addressAs) }
    }

    private fun selectAddress(addressAs: AddressAs) = setState { copy(selected = addressAs, hasSaveError = false) }

    private fun saveAndContinue() {
        val choice = currentState.selected ?: return
        if (currentState.isSaving) return
        viewModelScope.launch { saveSelection(choice) }
    }

    private suspend fun saveSelection(choice: AddressAs) {
        setState { copy(isSaving = true, hasSaveError = false) }
        val result = saveAddressAs(choice)
        setState { copy(isSaving = false, hasSaveError = result is AppResult.Failure) }
        result.onSuccess { sendEffect(GenderEffect.OpenAge) }
    }

    private fun goBack() = sendEffect(GenderEffect.GoBack)
}
