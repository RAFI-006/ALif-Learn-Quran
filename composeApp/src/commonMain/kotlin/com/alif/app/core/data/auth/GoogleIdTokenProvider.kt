package com.alif.app.core.data.auth

import com.alif.app.core.common.AppResult

/**
 * Shows the platform's Google account picker and returns a Google ID token for Firebase.
 * Android: Credential Manager. iOS: GoogleSignIn SDK (later). [AppError.Cancelled] if the user closes it.
 */
fun interface GoogleIdTokenProvider {
    suspend fun requestIdToken(): AppResult<String>

    /** Forgets the account chosen last time, so the next sign-in shows the picker again. Best effort. */
    suspend fun clearSignIn() = Unit
}
