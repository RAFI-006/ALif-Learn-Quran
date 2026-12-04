package com.alif.app.core.domain.model

/**
 * Teacher voice playback speed (schema §3.1 `voiceSpeed`); MP3s are always generated at normal speed,
 * so [rate] is applied by the player.
 */
enum class VoiceSpeed(val id: String, val rate: Float) {
    SLOW("slow", 0.85f),
    NORMAL("normal", 1f);

    companion object {
        fun fromId(id: String?): VoiceSpeed = entries.firstOrNull { it.id == id } ?: NORMAL
    }
}
