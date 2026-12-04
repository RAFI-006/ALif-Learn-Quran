package com.alif.app.core.domain.usecase

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.repository.ProfileRepository

/** Onboarding step 1 and Profile: the language Noor teaches in (saved on the phone). */
class SaveTeachingLanguageUseCase(private val profiles: ProfileRepository) {
    suspend operator fun invoke(language: TeachingLanguage): AppResult<Unit> = profiles.saveTeachingLanguage(language)
}
