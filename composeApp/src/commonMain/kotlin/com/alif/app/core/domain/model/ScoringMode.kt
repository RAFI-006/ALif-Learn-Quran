package com.alif.app.core.domain.model

/** Scorer mode (schema §3.2 `mode`): say the letter's name or its sound. */
enum class ScoringMode(val id: String) {
    NAME("name"),
    SOUND("sound"),
    UNKNOWN("unknown");

    companion object {
        fun fromId(id: String?): ScoringMode = entries.firstOrNull { it.id == id } ?: UNKNOWN
    }
}
