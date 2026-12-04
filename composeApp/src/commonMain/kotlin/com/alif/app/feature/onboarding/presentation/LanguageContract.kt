package com.alif.app.feature.onboarding.presentation

import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState
import com.alif.app.feature.onboarding.domain.OnboardingStep

data class LanguageState(
    val step: Int = OnboardingStep.LANGUAGE.number,
    val stepCount: Int = OnboardingStep.count,
    val languages: List<TeachingLanguage> = TeachingLanguage.entries,
    val defaultLanguage: TeachingLanguage = TeachingLanguage.Default,
    val selected: TeachingLanguage = TeachingLanguage.Default,
    val isSaving: Boolean = false,
    val hasSaveError: Boolean = false,
) : UiState {
    val canContinue: Boolean get() = !isSaving
}

sealed interface LanguageIntent : UiIntent {
    data class SelectLanguage(val language: TeachingLanguage) : LanguageIntent
    data object TapContinue : LanguageIntent
    data object TapBack : LanguageIntent
}

sealed interface LanguageEffect : UiEffect {
    data object OpenGender : LanguageEffect
    data object GoBack : LanguageEffect
}
