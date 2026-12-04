package com.alif.app.feature.lesson.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DownloadEstimateTest {
    @Test fun unknownForTheFirstTwoSeconds() =
        assertNull(minutesLeft(startedAtMs = 0, startBytes = 0, nowMs = 1_000, bytesDone = 5_000_000, bytesTotal = 299_000_000))

    @Test fun unknownWhileNothingArrived() =
        assertNull(minutesLeft(startedAtMs = 0, startBytes = 1_000, nowMs = 10_000, bytesDone = 1_000, bytesTotal = 299_000_000))

    @Test fun roundsUpToWholeMinutes() =
        // 1 MB/s with 171 MB left = 171 s → about 3 min.
        assertEquals(3, minutesLeft(startedAtMs = 0, startBytes = 118_000_000, nowMs = 10_000, bytesDone = 128_000_000, bytesTotal = 299_000_000))

    @Test fun underAMinuteIsZero() =
        assertEquals(0, minutesLeft(startedAtMs = 0, startBytes = 0, nowMs = 10_000, bytesDone = 100_000_000, bytesTotal = 120_000_000))
}
