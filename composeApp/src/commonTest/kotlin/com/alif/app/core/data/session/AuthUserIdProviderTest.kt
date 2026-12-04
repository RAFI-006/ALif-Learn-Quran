package com.alif.app.core.data.session

import com.alif.app.core.common.AppScope
import com.alif.app.core.common.DispatcherProvider
import com.alif.app.testing.FakeAuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AuthUserIdProviderTest {
    private class TestDispatchers(d: CoroutineDispatcher) : DispatcherProvider {
        override val main = d
        override val io = d
        override val default = d
    }

    @Test fun followsTheSignedInUserAndFallsBackToLocal() = runTest {
        val auth = FakeAuthRepository()
        val users = AuthUserIdProvider(auth, AppScope(TestDispatchers(UnconfinedTestDispatcher(testScheduler))))
        assertEquals(LOCAL_UID, users.uid.value)
        auth.signInWithGoogle()
        assertEquals(FakeAuthRepository.TEST_USER.uid, users.uid.value)
        auth.signOut(clearLocalData = false)
        assertEquals(LOCAL_UID, users.uid.value)
    }
}
