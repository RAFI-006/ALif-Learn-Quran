package com.alif.app.core.data.remote.model

import dev.gitlive.firebase.firestore.BaseTimestamp
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

/** `users/{uid}/attempts/{attemptId}` (schema §3.2). Append-only; never audio. */
@Serializable
data class AttemptDoc(
    val attemptId: String = "",
    val sessionId: String? = null,
    val chapterId: String = "",
    val letterId: String = "",
    val letterChar: String = "",
    val lessonItemId: String? = null,
    val step: String = "",
    val mode: String = "",
    val attemptNo: Int = 1,
    val countsAsTry: Boolean = true,
    val result: String = "",
    val pronunciationScore: Int? = null,
    val heardLetterId: String? = null,
    val heardTokens: String? = null,
    val confidence: Float? = null,
    val soundedLikeLetterId: String? = null,
    val recordingMs: Long? = null,
    val inferenceMs: Long? = null,
    val handwritingScore: Int? = null,
    val strokeCount: Int? = null,
    val tracingCoverage: Float? = null,
    val startPointOk: Boolean? = null,
    val directionOk: Boolean? = null,
    val timeSpentMs: Long = 0,
    val teacherId: String = "",
    val responseKeys: List<String> = emptyList(),
    val misheardFlag: Boolean = false,
    val misheardAt: Timestamp? = null,
    val modelVersion: String = "",
    val scorerVersion: String = "",
    val appVersion: String = "",
    val platform: String = "",
    val deviceModel: String? = null,
    val osVersion: String? = null,
    val createdAt: Timestamp? = null,
    val syncedAt: BaseTimestamp? = null,
    val schemaVersion: Int = 1,
)
