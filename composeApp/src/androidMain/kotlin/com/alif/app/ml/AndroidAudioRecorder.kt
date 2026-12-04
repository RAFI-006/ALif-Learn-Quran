package com.alif.app.ml

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.alif.app.ml.audio.AudioRecorder
import com.alif.app.ml.audio.SAMPLE_RATE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

/**
 * 16 kHz mono recording with simple voice-activity detection (same idea as the POC):
 * learn the room's noise for 250 ms, start when the voice is louder, stop after 0.7 s of quiet.
 */
class AndroidAudioRecorder : AudioRecorder {
    @Volatile private var cancelled = false

    @SuppressLint("MissingPermission") // asked on the Microphone Access screen / at the lesson mic (MicPermission)
    override suspend fun recordUtterance(maxMillis: Long, silenceStopMillis: Long, onLevel: (Float) -> Unit): FloatArray? =
        withContext(Dispatchers.IO) {
            cancelled = false
            val minBuf = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val recorder = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minBuf * 2)
            val frame = ShortArray(SAMPLE_RATE / 50)              // 20 ms frames
            val out = ArrayList<Float>(SAMPLE_RATE * 4)
            var noiseSum = 0.0; var noiseN = 0; var threshold = 0.02
            var started = false; var speechAtMs = 0L; var loudAtMs = 0L; var elapsedMs = 0L
            try {
                recorder.startRecording()
                while (isActive && !cancelled) {
                    val n = recorder.read(frame, 0, frame.size)
                    if (n <= 0) continue
                    var sum = 0.0
                    for (i in 0 until n) { val v = frame[i] / 32768f; out.add(v); sum += v * v }
                    val rms = sqrt(sum / n)
                    onLevel(rms.toFloat())
                    elapsedMs += 20
                    if (elapsedMs <= 250) { noiseSum += rms; noiseN++; continue }
                    if (noiseN > 0) { threshold = (noiseSum / noiseN * 3.5).coerceIn(0.015, 0.08); noiseN = 0 }
                    if (rms > threshold) { loudAtMs = elapsedMs; if (!started) { started = true; speechAtMs = elapsedMs } }
                    if (started && (elapsedMs - loudAtMs > silenceStopMillis || elapsedMs - speechAtMs > maxMillis)) break
                    if (!started && elapsedMs > 6_000) break
                }
            } finally {
                runCatching { recorder.stop() }
                recorder.release()
            }
            if (!started || cancelled) null else out.toFloatArray()
        }

    override fun cancel() { cancelled = true }
}
