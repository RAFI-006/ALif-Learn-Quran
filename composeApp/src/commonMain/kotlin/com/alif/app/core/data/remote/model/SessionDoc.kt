package com.alif.app.core.data.remote.model

import dev.gitlive.firebase.firestore.BaseTimestamp
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

/** (future) `users/{uid}/sessions/{sessionId}` (schema §3.4). */
@Serializable
data class SessionDoc(
    val sessionId: String = "",
    val chapterId: String = "",
    val letterIds: List<String> = emptyList(),
    val startedAt: Timestamp? = null,
    val endedAt: Timestamp? = null,
    val durationMs: Long = 0,
    val attemptsCount: Int = 0,
    val lettersMastered: Int = 0,
    val appVersion: String = "",
    val platform: String = "",
    val syncedAt: BaseTimestamp? = null,
    val schemaVersion: Int = 1,
)
