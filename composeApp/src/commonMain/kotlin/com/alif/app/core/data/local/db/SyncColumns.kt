package com.alif.app.core.data.local.db

/**
 * Room-only sync columns on every synced table (schema §2), embedded without a prefix so the
 * columns are named `syncState`, `updatedAt`, `syncedAt`, `syncError`, `syncAttempts`.
 * Only `updatedAt` goes to Firestore; Firestore sets its own `syncedAt` server time.
 */
data class SyncColumns(
    val syncState: SyncState = SyncState.PENDING,
    val updatedAt: Long,
    val syncedAt: Long? = null,
    val syncError: String? = null,
    val syncAttempts: Int = 0,
) {
    /** The row changed locally again: upload it on the next sync. */
    fun touched(now: Long) = copy(syncState = SyncState.PENDING, updatedAt = now)

    companion object {
        /** A row just changed on this phone: waiting for upload. */
        fun pending(now: Long) = SyncColumns(updatedAt = now)

        /** A row that came from the server: nothing to upload. */
        fun synced(updatedAt: Long, now: Long) = SyncColumns(SyncState.SYNCED, updatedAt, syncedAt = now)
    }
}
