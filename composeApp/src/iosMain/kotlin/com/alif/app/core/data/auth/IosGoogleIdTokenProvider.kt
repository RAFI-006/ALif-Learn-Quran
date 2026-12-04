package com.alif.app.core.data.auth

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult

// TODO: iOS phase — GoogleSignIn SDK (GIDSignIn) for the ID token, plus Sign in with Apple.
class IosGoogleIdTokenProvider : GoogleIdTokenProvider {
    override suspend fun requestIdToken(): AppResult<String> =
        AppResult.Failure(AppError.Auth("Google sign-in is not set up on iOS yet"))
}
