package com.alif.app.ml.audio

/**
 * Records ONE utterance: starts listening, stops ~0.7 s after the speaker goes quiet (max ~4 s).
 * Returns 16 kHz mono float samples, or null if nothing was said.
 * Platform implementations: androidMain (AudioRecord), iosMain (AVAudioEngine — TODO).
 */
interface AudioRecorder {
    suspend fun recordUtterance(
        maxMillis: Long = 4_000,
        silenceStopMillis: Long = 700,
        onLevel: (Float) -> Unit = {},
    ): FloatArray?

    fun cancel()
}

const val SAMPLE_RATE = 16_000
