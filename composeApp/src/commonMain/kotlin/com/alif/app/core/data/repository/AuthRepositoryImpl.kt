package com.alif.app.core.data.repository

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.AppScope
import com.alif.app.core.common.runCatchingApp
import com.alif.app.core.data.auth.GoogleIdTokenProvider
import com.alif.app.core.data.auth.toAuthUser
import com.alif.app.core.data.local.db.dao.ProfileDao
import com.alif.app.core.data.local.db.dao.UserDataDao
import com.alif.app.core.data.mapper.withAuthUser
import com.alif.app.core.data.session.LOCAL_UID
import com.alif.app.core.domain.model.AuthUser
import com.alif.app.core.domain.repository.AuthRepository
import com.alif.app.core.platform.currentTimeMillis
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Google → Firebase Auth. After sign-in, rows made on this phone before sign-in ([LOCAL_UID]) are
 * attached to the user. A returning user on a new phone gets no empty profile here: the restore
 * flow downloads `users/{uid}` instead, so a blank profile can never overwrite the server copy.
 */
class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val google: GoogleIdTokenProvider,
    private val userData: UserDataDao,
    private val profiles: ProfileDao,
    appScope: AppScope,
) : AuthRepository {

    override val currentUser: StateFlow<AuthUser?> = auth.authStateChanged
        .map { it?.toAuthUser() }
        .stateIn(appScope, SharingStarted.Eagerly, auth.currentUser?.toAuthUser())

    override suspend fun signInWithGoogle(): AppResult<AuthUser> =
        when (val token = google.requestIdToken()) {
            is AppResult.Success -> signInWithIdToken(token.data)
            is AppResult.Failure -> token
        }

    override suspend fun signOut(clearLocalData: Boolean): AppResult<Unit> = runCatchingApp(::authError) {
        val uid = currentUser.value?.uid
        auth.signOut()
        google.clearSignIn()
        if (clearLocalData && uid != null) userData.clear(uid)
    }

    private suspend fun signInWithIdToken(idToken: String): AppResult<AuthUser> =
        runCatchingApp(::authError) {
            val result = auth.signInWithCredential(GoogleAuthProvider.credential(idToken, null))
            val user = requireNotNull(result.user?.toAuthUser()) { "Firebase returned no user" }
            attachLocalData(user)
            user
        }

    private suspend fun attachLocalData(user: AuthUser) {
        userData.claim(from = LOCAL_UID, to = user.uid)
        profiles.get(user.uid)?.let { profiles.upsert(it.withAuthUser(user, currentTimeMillis())) }
    }
}

private fun authError(error: Throwable): AppError = AppError.Auth(error.message)
