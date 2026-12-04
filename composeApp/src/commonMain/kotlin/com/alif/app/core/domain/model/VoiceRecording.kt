package com.alif.app.core.domain.model

/**
 * One Say-step recording, kept only for beta voice collection (16 kHz mono samples, the same buffer
 * that was scored). [attemptId] links it to `users/{uid}/attempts/{attemptId}`.
 */
class VoiceRecording(
    val attemptId: String,
    val glyph: String,
    val mode: ScoringMode,
    val result: AttemptResult,
    val samples: FloatArray,
)
