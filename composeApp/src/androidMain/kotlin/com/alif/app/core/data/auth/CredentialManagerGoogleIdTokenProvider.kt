package com.alif.app.core.data.auth

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

/**
 * "Sign in with Google" button flow via Credential Manager. [webClientId] is the OAuth web client
 * (`default_web_client_id`, generated from google-services.json): Firebase verifies tokens for it.
 */
class CredentialManagerGoogleIdTokenProvider(
    private val currentActivity: () -> Activity?,
    private val webClientId: String,
) : GoogleIdTokenProvider {

    override suspend fun requestIdToken(): AppResult<String> {
        val activity = currentActivity() ?: return AppResult.Failure(AppError.Auth("No activity for the account picker"))
        return try {
            idTokenOf(CredentialManager.create(activity).getCredential(activity, request()).credential)
        } catch (e: GetCredentialCancellationException) {
            AppResult.Failure(AppError.Cancelled)
        } catch (e: GetCredentialException) {
            AppResult.Failure(AppError.Auth(e.message))
        } catch (e: GoogleIdTokenParsingException) {
            AppResult.Failure(AppError.Auth(e.message))
        }
    }

    override suspend fun clearSignIn() {
        val activity = currentActivity() ?: return
        try {
            CredentialManager.create(activity).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: ClearCredentialException) {
            // Best effort: Firebase is already signed out; the picker may just pre-select the old account.
        }
    }

    private fun request() = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
        .build()

    private fun idTokenOf(credential: Credential): AppResult<String> =
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            AppResult.Success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
        } else {
            AppResult.Failure(AppError.Auth("Unexpected credential type: ${credential.type}"))
        }
}
