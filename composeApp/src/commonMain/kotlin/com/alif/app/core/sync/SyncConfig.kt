package com.alif.app.core.sync

/** Sync timings and limits (schema §5). */
object SyncConfig {
    /** Firestore allows at most 500 writes in one batch. */
    const val MAX_BATCH_WRITES = 500
    const val PERIODIC_SYNC_HOURS = 6L
    const val BACKOFF_BASE_MS = 30_000L
    const val BACKOFF_MAX_MS = 3_600_000L

    /** Stops doubling here; the cap above applies long before. */
    const val BACKOFF_MAX_DOUBLINGS = 16
}
