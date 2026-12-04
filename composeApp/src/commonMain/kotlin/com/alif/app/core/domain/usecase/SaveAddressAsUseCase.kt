package com.alif.app.core.domain.usecase

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.repository.ProfileRepository

/** Onboarding step 2 and Profile: how Noor addresses the learner (saved on the phone). */
class SaveAddressAsUseCase(private val profiles: ProfileRepository) {
    suspend operator fun invoke(addressAs: AddressAs): AppResult<Unit> = profiles.saveAddressAs(addressAs)
}
