package com.alif.app.core.data.local.db

/** Sync state of a local row (schema §2). Stored as its lowercase [id]. */
enum class SyncState(val id: String) {
    PENDING("pending"),
    SYNCED("synced"),
    FAILED("failed");

    companion object {
        fun fromId(id: String): SyncState = entries.firstOrNull { it.id == id } ?: PENDING
    }
}
