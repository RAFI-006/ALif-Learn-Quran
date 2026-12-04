package com.alif.app.core.sync

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SyncBackOffTest {
    @Test fun delayDoublesAndIsCapped() {
        val b = SyncBackOff(baseMs = 1_000, maxMs = 10_000)
        assertEquals(listOf(1_000L, 2_000L, 4_000L, 8_000L, 10_000L, 10_000L), (1..6).map(b::delayMs))
    }

    @Test fun waitsAfterAFailureAndResetsAfterASuccess() {
        val b = SyncBackOff(baseMs = 1_000, maxMs = 10_000)
        b.onFailure(now = 0)
        assertFalse(b.canRun(999))
        assertTrue(b.canRun(1_000))
        b.onFailure(now = 1_000)
        assertFalse(b.canRun(2_999))
        b.onSuccess()
        assertTrue(b.canRun(0))
    }
}
