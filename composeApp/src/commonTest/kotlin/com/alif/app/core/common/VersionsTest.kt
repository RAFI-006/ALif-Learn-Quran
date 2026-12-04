package com.alif.app.core.common

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VersionsTest {
    @Test fun comparesNumbersNotText() {
        assertTrue(compareVersions("alif-phoneme-1.10.0", "alif-phoneme-1.9.2") > 0)
        assertTrue(compareVersions("1.1.0", "1.2") < 0)
        assertEquals(0, compareVersions("1.1", "1.1.0"))
        assertEquals(0, compareVersions("alif-phoneme-1.1.0", "1.1.0"))
    }

    @Test fun newerOnlyWhenStrictlyGreaterOrNothingInstalled() {
        assertTrue(isNewerVersion("alif-letter-1.2-family", "alif-letter-1.1-family"))
        assertFalse(isNewerVersion("alif-letter-1.1-family", "alif-letter-1.1-family"))
        assertFalse(isNewerVersion("1.0.0", "1.1.0"))
        assertTrue(isNewerVersion("1.0.0", null))
    }
}
