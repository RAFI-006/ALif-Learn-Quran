package com.alif.app.core.data.sync

import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.data.mapper.TestRows
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileMergeTest {
    private val base = TestRows.profile

    @Test fun newerLocalWinsAndMustBeUploaded() {
        val local = base.copy(teacherId = "noor", sync = base.sync.copy(syncState = SyncState.PENDING, updatedAt = 200))
        val server = base.copy(teacherId = "khurram", sync = base.sync.copy(updatedAt = 100))
        val m = requireNotNull(mergeProfile(local, server))
        assertEquals("noor", m.teacherId)
        assertEquals(SyncState.PENDING, m.sync.syncState)
    }

    @Test fun newerServerWinsAndStaysSynced() {
        val local = base.copy(teacherId = "noor", sync = base.sync.copy(syncState = SyncState.PENDING, updatedAt = 100))
        val server = base.copy(teacherId = "khurram", sync = base.sync.copy(updatedAt = 200))
        val m = requireNotNull(mergeProfile(local, server))
        assertEquals("khurram", m.teacherId)
        assertEquals(SyncState.SYNCED, m.sync.syncState)
    }

    @Test fun subscriptionAlwaysComesFromTheServerAndProvidersAreJoined() {
        val local = base.copy(authProviders = listOf("google"), subscriptionPlan = "premium", sync = base.sync.copy(updatedAt = 300))
        val server = base.copy(authProviders = listOf("apple"), subscriptionPlan = "free", sync = base.sync.copy(updatedAt = 100))
        val m = requireNotNull(mergeProfile(local, server))
        assertEquals("free", m.subscriptionPlan)
        assertEquals(listOf("google", "apple"), m.authProviders)
    }
}
