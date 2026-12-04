package com.alif.app.feature.onboarding.presentation

import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState
import com.alif.app.feature.onboarding.domain.OnboardingStep

/** Age group; picking a tile enables Continue. */
data class AgeState(
    val step: Int = OnboardingStep.AGE.number,
    val stepCount: Int = OnboardingStep.count,
    val ages: List<AgeGroup> = AgeGroup.tiles,
    val selected: AgeGroup? = null,
    val isSaving: Boolean = false,
    val hasSaveError: Boolean = false,
) : UiState {
    val canContinue: Boolean get() = selected != null && !isSaving
}

sealed interface AgeIntent : UiIntent {
    data class SelectAge(val ageGroup: AgeGroup) : AgeIntent
    data object TapContinue : AgeIntent
    data object TapBack : AgeIntent
}

sealed interface AgeEffect : UiEffect {
    data object OpenHome : AgeEffect
    data object GoBack : AgeEffect
}
