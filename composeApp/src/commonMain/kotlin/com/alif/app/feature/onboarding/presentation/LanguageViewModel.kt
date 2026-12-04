package com.alif.app.feature.onboarding.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.onSuccess
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.usecase.GetProfileUseCase
import com.alif.app.core.presentation.MviViewModel
import com.alif.app.core.domain.usecase.SaveTeachingLanguageUseCase
import kotlinx.coroutines.launch

/** Step 1: the language Noor teaches in. Pre-selects the saved choice; saves it (on the phone) on Continue. */
class LanguageViewModel(
    private val getProfile: GetProfileUseCase,
    private val saveTeachingLanguage: SaveTeachingLanguageUseCase,
) : MviViewModel<LanguageState, LanguageIntent, LanguageEffect>(LanguageState()) {

    private var hasUserChosen = false

    init {
        viewModelScope.launch { restoreSavedChoice() }
    }

    override fun onIntent(intent: LanguageIntent) = when (intent) {
        is LanguageIntent.SelectLanguage -> selectLanguage(intent.language)
        LanguageIntent.TapContinue -> saveAndContinue()
        LanguageIntent.TapBack -> goBack()
    }

    private suspend fun restoreSavedChoice() {
        getProfile().onSuccess(::showSavedChoice)
    }

    private fun showSavedChoice(profile: UserProfile) {
        if (!hasUserChosen) setState { copy(selected = profile.teachingLanguage) }
    }

    private fun selectLanguage(language: TeachingLanguage) {
        hasUserChosen = true
        setState { copy(selected = language, hasSaveError = false) }
    }

    private fun saveAndContinue() {
        if (currentState.isSaving) return
        viewModelScope.launch { saveSelection() }
    }

    private suspend fun saveSelection() {
        setState { copy(isSaving = true, hasSaveError = false) }
        val result = saveTeachingLanguage(currentState.selected)
        setState { copy(isSaving = false, hasSaveError = result is AppResult.Failure) }
        result.onSuccess { sendEffect(LanguageEffect.OpenGender) }
    }

    private fun goBack() = sendEffect(LanguageEffect.GoBack)
}
