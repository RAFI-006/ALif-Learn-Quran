package com.alif.app.feature.auth.domain

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.AuthUser
import com.alif.app.core.domain.repository.AuthRepository

/** Google account picker → Firebase sign-in. */
class SignInWithGoogleUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(): AppResult<AuthUser> = auth.signInWithGoogle()
}
