package com.alif.app.core.data.remote

import com.alif.app.core.data.remote.model.VoiceLineDto
import com.alif.app.core.data.remote.model.VoiceLinesDto

/** The voice-line Cloud Functions and the Storage files they point to. Signed-in users only. */
interface VoiceRemoteDataSource {
    suspend fun getVoiceLine(teacherId: String, lang: String, key: String): VoiceLineDto
    suspend fun getVoiceLines(teacherId: String, lang: String, keys: List<String>): VoiceLinesDto

    /** A short-lived HTTPS URL for a Storage path, for the file downloader. */
    suspend fun downloadUrl(storagePath: String): String
}
