package com.alif.app.core.data.remote.model

import kotlinx.serialization.Serializable

/** Request of the `getVoiceLine` callable (schema §6). */
@Serializable
data class VoiceLineRequest(val teacherId: String, val lang: String, val key: String)

/** Request of the batch `getVoiceLines` callable. */
@Serializable
data class VoiceLinesRequest(val teacherId: String, val lang: String, val keys: List<String>)

/** One generated line: [text] is what the MP3 at [storagePath] was made from; [hash] names the file. */
@Serializable
data class VoiceLineDto(
    val key: String = "",
    val text: String = "",
    val hash: String = "",
    val storagePath: String = "",
)

/** `getVoiceLines` reply: [missing] = no such key on the server, [failed] = retry on the next sync. */
@Serializable
data class VoiceLinesDto(
    val lines: List<VoiceLineDto> = emptyList(),
    val missing: List<String> = emptyList(),
    val failed: List<String> = emptyList(),
    val generatedCount: Int = 0,
)
