package com.alif.app.core.domain.usecase

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.sync.SyncManager
import com.alif.app.core.sync.SyncReport
import com.alif.app.testing.FakeAuthRepository
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SignOutUseCaseTest {
    private val auth = FakeAuthRepository(FakeAuthRepository.TEST_USER)

    private fun signOut(result: AppResult<SyncReport>) = SignOutUseCase(SyncManager { result }, auth)

    @Test fun clearsLocalDataAfterASuccessfulFinalUpload() = runTest {
        signOut(AppResult.Success(SyncReport())).invoke()
        assertEquals(true, auth.lastSignOutCleared)
        assertNull(auth.currentUser.value)
    }

    @Test fun keepsLocalDataWhenTheFinalUploadFails() = runTest {
        signOut(AppResult.Failure(AppError.Network("offline"))).invoke()
        assertEquals(false, auth.lastSignOutCleared)
        assertNull(auth.currentUser.value)
    }

    @Test fun signsOutEvenWhenTheFinalUploadNeverFinishes() = runTest {
        SignOutUseCase(SyncManager { awaitCancellation() }, auth).invoke()
        assertEquals(false, auth.lastSignOutCleared)
        assertNull(auth.currentUser.value)
    }
}
