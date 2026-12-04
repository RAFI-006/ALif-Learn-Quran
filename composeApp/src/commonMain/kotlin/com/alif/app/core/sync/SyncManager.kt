package com.alif.app.core.sync

import com.alif.app.core.common.AppResult

/**
 * Offline first: the app always reads/writes Room; sync uploads `pending` rows, downloads the user's
 * profile + progress and merges them (schema §5). Audio is uploaded only in the beta ([RecordingUpload]).
 */
fun interface SyncManager {
    /** One full pass for the signed-in user. Does nothing when signed out. Retrying is the scheduler's job. */
    suspend fun syncNow(): AppResult<SyncReport>
}

/** What one pass did. [restoredProfile] = this phone had no profile and got the server's copy. */
data class SyncReport(
    val profileUploaded: Boolean = false,
    val restoredProfile: Boolean = false,
    val progressUploaded: Int = 0,
    val attemptsUploaded: Int = 0,
    /** Config/manifest refresh is best effort: a failure here does not fail the user-data sync. */
    val contentRefreshed: Boolean = false,
    /** Teacher lines downloaded by the prefetch (best effort, like the content refresh). */
    val voiceLinesDownloaded: Int = 0,
    /** Beta voice collection only (best effort; a failed file waits for the next pass). */
    val recordingsUploaded: Int = 0,
) {
    companion object {
        val SKIPPED = SyncReport()
    }
}
