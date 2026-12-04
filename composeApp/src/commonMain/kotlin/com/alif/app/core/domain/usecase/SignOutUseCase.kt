package com.alif.app.core.domain.usecase

import com.alif.app.core.common.AppConfig
import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.repository.AuthRepository
import com.alif.app.core.sync.SyncManager
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Schema §5 "Signing out": a final upload, then clear the user's tables. If the upload fails (offline),
 * the rows stay on the phone under that uid so nothing is lost; they upload on the next sign-in.
 * The upload is capped by [AppConfig.SIGN_OUT_UPLOAD_TIMEOUT_MS] so an offline phone still signs out.
 */
class SignOutUseCase(private val sync: SyncManager, private val auth: AuthRepository) {
    suspend operator fun invoke(): AppResult<Unit> {
        val uploaded = withTimeoutOrNull(AppConfig.SIGN_OUT_UPLOAD_TIMEOUT_MS) { sync.syncNow() } is AppResult.Success
        return auth.signOut(clearLocalData = uploaded)
    }
}
