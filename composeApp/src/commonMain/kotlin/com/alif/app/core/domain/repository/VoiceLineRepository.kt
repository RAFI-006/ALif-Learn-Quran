package com.alif.app.core.domain.repository

import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.VoiceLine

/**
 * Teacher lines (schema §6). Text comes from `response_lines`; audio from the phone cache first, then
 * the `getVoiceLine` function + Storage. The app never calls ElevenLabs.
 */
interface VoiceLineRepository {
    /** The language to speak: [preferred] when its lines are on the phone, else the fallback language. */
    suspend fun resolveLanguage(preferred: String): String

    /** Every line key this language has on the phone (for picking playlist variants). */
    suspend fun keys(lang: String): Set<String>

    /**
     * One line, ready to speak. Cached file → plays offline; otherwise one quick fetch; if that fails the
     * line comes back with `filePath = null` (caption only). `null` = this language has no such key.
     */
    suspend fun line(teacher: Teacher, lang: String, key: String): VoiceLine?
}
