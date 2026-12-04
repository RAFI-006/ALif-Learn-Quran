package com.alif.app.feature.onboarding.presentation

import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState
import com.alif.app.feature.onboarding.domain.OnboardingStep

/** How Noor should address the learner; `null` until they choose (Continue stays disabled). */
data class GenderState(
    val step: Int = OnboardingStep.ADDRESS.number,
    val stepCount: Int = OnboardingStep.count,
    val selected: AddressAs? = null,
    val isSaving: Boolean = false,
    val hasSaveError: Boolean = false,
) : UiState {
    val canContinue: Boolean get() = selected != null && !isSaving
}

sealed interface GenderIntent : UiIntent {
    data class SelectAddress(val addressAs: AddressAs) : GenderIntent
    data object TapContinue : GenderIntent
    data object TapBack : GenderIntent
}

sealed interface GenderEffect : UiEffect {
    data object OpenAge : GenderEffect
    data object GoBack : GenderEffect
}
