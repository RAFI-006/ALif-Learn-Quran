package com.alif.app.ml.audio

import kotlin.math.abs
import kotlin.math.max

/**
 * Same preparation the model was tested with:
 * gentle trim (2% of peak, 0.35 s padding — a harsher trim cut off quiet sounds like ف and ح),
 * DC removal, peak-normalise to 0.9, minimum length 0.6 s.
 */
object AudioPreprocessor {
    fun prepare(samples: FloatArray, sampleRate: Int = SAMPLE_RATE): FloatArray {
        if (samples.isEmpty()) return samples
        val trimmed = trimSilence(samples, sampleRate)
        val mean = trimmed.average().toFloat()
        val centered = FloatArray(trimmed.size) { trimmed[it] - mean }
        val padded = padToMinLength(centered, (0.6f * sampleRate).toInt())
        return peakNormalize(padded, 0.9f)
    }

    fun trimSilence(x: FloatArray, sampleRate: Int): FloatArray {
        var peak = 0f
        for (v in x) peak = max(peak, abs(v))
        val threshold = max(0.005f, peak * 0.02f)
        val pad = (0.35f * sampleRate).toInt()
        var start = 0
        while (start < x.size && abs(x[start]) < threshold) start++
        var end = x.size - 1
        while (end > start && abs(x[end]) < threshold) end--
        val from = (start - pad).coerceAtLeast(0)
        val to = (end + pad).coerceAtMost(x.size)
        return if (from < to) x.copyOfRange(from, to) else x
    }

    private fun padToMinLength(x: FloatArray, minLen: Int): FloatArray {
        if (x.size >= minLen) return x
        val out = FloatArray(minLen)
        x.copyInto(out, destinationOffset = (minLen - x.size) / 2)
        return out
    }

    private fun peakNormalize(x: FloatArray, target: Float): FloatArray {
        var peak = 0f
        for (v in x) peak = max(peak, abs(v))
        if (peak <= 0f) return x
        val g = target / peak
        return FloatArray(x.size) { x[it] * g }
    }
}
