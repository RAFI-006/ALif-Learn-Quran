package com.alif.app.feature.onboarding.domain

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.repository.ProfileRepository

/** Last onboarding step: saves the age answer (or `PREFER_NOT_TO_SAY`), then marks onboarding done. */
class CompleteOnboardingUseCase(private val profiles: ProfileRepository) {
    suspend operator fun invoke(ageGroup: AgeGroup?): AppResult<Unit> =
        when (val saved = profiles.saveAgeGroup(ageGroup)) {
            is AppResult.Success -> profiles.markOnboarded()
            is AppResult.Failure -> saved
        }
}
