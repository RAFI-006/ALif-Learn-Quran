package com.alif.app.core.data.recording

import kotlin.test.Test
import kotlin.test.assertEquals

class WavEncoderTest {
    private val samples = floatArrayOf(0f, 1f, -1f, 0.5f, 2f)
    private val wav = WavEncoder.encode(samples, SAMPLE_RATE)

    private fun ascii(at: Int) = (at until at + 4).map { wav[it].toInt().toChar() }.joinToString("")
    private fun int(at: Int) = (0 until 4).sumOf { (wav[at + it].toInt() and 0xFF) shl (it * 8) }
    private fun short(at: Int) = ((wav[at].toInt() and 0xFF) or (wav[at + 1].toInt() shl 8))

    @Test fun headerIsPcm16MonoAt16kHz() {
        assertEquals("RIFF", ascii(0))
        assertEquals(36 + samples.size * 2, int(4))
        assertEquals("WAVE", ascii(8))
        assertEquals("fmt ", ascii(12))
        assertEquals(1, short(20))            // PCM
        assertEquals(1, short(22))            // mono
        assertEquals(SAMPLE_RATE, int(24))
        assertEquals(SAMPLE_RATE * 2, int(28)) // byte rate
        assertEquals(2, short(32))            // block align
        assertEquals(16, short(34))           // bits per sample
        assertEquals("data", ascii(36))
        assertEquals(samples.size * 2, int(40))
        assertEquals(44 + samples.size * 2, wav.size)
    }

    @Test fun samplesAreScaledAndClipped() {
        val pcm = samples.indices.map { short(44 + it * 2).toShort().toInt() }
        assertEquals(listOf(0, 32767, -32767, 16384, 32767), pcm)
    }

    private companion object {
        const val SAMPLE_RATE = 16_000
    }
}
