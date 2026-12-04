package com.alif.app.core.data.remote.model

import dev.gitlive.firebase.firestore.BaseTimestamp
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

/** `users/{uid}/progress/{letterId}` (schema §3.3). */
@Serializable
data class ProgressDoc(
    val letterId: String = "",
    val chapterId: String = "",
    val status: String = "",
    val unlockedAt: Timestamp? = null,
    val startedAt: Timestamp? = null,
    val masteredAt: Timestamp? = null,
    val bestPronunciationScore: Int = 0,
    val bestHandwritingScore: Int = 0,
    val lastPronunciationScore: Int? = null,
    val lastHandwritingScore: Int? = null,
    val overallScore: Int = 0,
    val attemptsCount: Int = 0,
    val passCount: Int = 0,
    val failCount: Int = 0,
    val needsReview: Boolean = false,
    val reviewDueAt: Timestamp? = null,
    val reviewCount: Int = 0,
    val timeSpentMs: Long = 0,
    val lastPracticedAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
    val syncedAt: BaseTimestamp? = null,
    val schemaVersion: Int = 1,
)
