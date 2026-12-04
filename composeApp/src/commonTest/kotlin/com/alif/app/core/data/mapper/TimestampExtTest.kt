package com.alif.app.core.data.mapper

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TimestampExtTest {
    @Test fun millisSurviveTheRoundTrip() = listOf(0L, 1L, 999L, 1_000L, TestRows.NOW).forEach {
        assertEquals(it, it.toTimestamp().toMillis())
    }

    @Test fun splitsIntoSecondsAndNanos() {
        val ts = TestRows.NOW.toTimestamp()
        assertEquals(TestRows.NOW / 1000, ts.seconds)
        assertEquals(123_000_000, ts.nanoseconds)
    }

    @Test fun nullStaysNull() {
        assertNull((null as Long?).toTimestampOrNull())
        assertNull(null.toMillisOrNull())
    }
}
