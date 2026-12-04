package com.alif.app.core.data.recording

import kotlin.math.roundToInt

/** Float samples (-1..1) → a WAV file: PCM 16-bit, mono, little-endian, 44-byte header. */
object WavEncoder {
    fun encode(samples: FloatArray, sampleRate: Int): ByteArray {
        val dataSize = samples.size * BYTES_PER_SAMPLE
        val out = WavWriter(HEADER_SIZE + dataSize)
        out.header(dataSize, sampleRate)
        samples.forEach { out.short(it.toPcm16()) }
        return out.bytes
    }

    private fun WavWriter.header(dataSize: Int, sampleRate: Int) {
        ascii("RIFF"); int(HEADER_SIZE - RIFF_PREAMBLE + dataSize); ascii("WAVE")
        ascii("fmt "); int(FMT_CHUNK_SIZE); short(PCM_FORMAT); short(CHANNELS)
        int(sampleRate); int(sampleRate * CHANNELS * BYTES_PER_SAMPLE)
        short(CHANNELS * BYTES_PER_SAMPLE); short(BITS_PER_SAMPLE)
        ascii("data"); int(dataSize)
    }

    private fun Float.toPcm16(): Int = (coerceIn(-1f, 1f) * Short.MAX_VALUE).roundToInt()

    private const val HEADER_SIZE = 44
    private const val RIFF_PREAMBLE = 8
    private const val FMT_CHUNK_SIZE = 16
    private const val PCM_FORMAT = 1
    private const val CHANNELS = 1
    private const val BITS_PER_SAMPLE = 16
    private const val BYTES_PER_SAMPLE = BITS_PER_SAMPLE / 8
}

/** Fills a fixed-size buffer front to back, little-endian. */
private class WavWriter(size: Int) {
    val bytes = ByteArray(size)
    private var pos = 0

    fun ascii(text: String) = text.forEach { bytes[pos++] = it.code.toByte() }

    fun short(value: Int) = repeat(2) { bytes[pos++] = (value shr (it * 8)).toByte() }

    fun int(value: Int) = repeat(4) { bytes[pos++] = (value shr (it * 8)).toByte() }
}
