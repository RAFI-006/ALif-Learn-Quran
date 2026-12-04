package com.alif.app.core.domain.usecase

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.repository.ProfileRepository

/** Profile: changes the learner's age group (saved on the phone, synced later). */
class SaveAgeGroupUseCase(private val profiles: ProfileRepository) {
    suspend operator fun invoke(ageGroup: AgeGroup): AppResult<Unit> = profiles.saveAgeGroup(ageGroup)
}
