package com.alif.app.core.domain.model

/** Per-letter status (schema §3.3). [rank] orders them for the sync merge: the more advanced wins. */
enum class ProgressStatus(val id: String, val rank: Int) {
    UNKNOWN("unknown", -1),
    LOCKED("locked", 0),
    UNLOCKED("unlocked", 1),
    IN_PROGRESS("in_progress", 2),
    MASTERED("mastered", 3);

    companion object {
        fun fromId(id: String?): ProgressStatus = entries.firstOrNull { it.id == id } ?: UNKNOWN
    }
}
