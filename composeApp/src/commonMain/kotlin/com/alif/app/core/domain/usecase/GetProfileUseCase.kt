package com.alif.app.core.domain.usecase

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.repository.ProfileRepository

/** Reads the saved onboarding answers once (splash routing, pre-selecting what the learner chose before). */
class GetProfileUseCase(private val profiles: ProfileRepository) {
    suspend operator fun invoke(): AppResult<UserProfile> = profiles.getProfile()
}
