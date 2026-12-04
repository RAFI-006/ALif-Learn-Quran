package com.alif.app.core.data.local.db.entity

import androidx.room.Embedded
import androidx.room.Entity
import com.alif.app.core.data.local.db.SyncColumns

/** Mirrors `users/{uid}/progress/{letterId}` (schema §3.3). A summary: can be rebuilt from attempts. */
@Entity(tableName = "progress", primaryKeys = ["uid", "letterId"])
data class ProgressEntity(
    val uid: String,
    val letterId: String,
    val chapterId: String,
    val status: String,
    val unlockedAt: Long? = null,
    val startedAt: Long? = null,
    val masteredAt: Long? = null,
    val bestPronunciationScore: Int = 0,
    val bestHandwritingScore: Int = 0,
    val lastPronunciationScore: Int? = null,
    val lastHandwritingScore: Int? = null,
    val overallScore: Int = 0,
    val attemptsCount: Int = 0,
    val passCount: Int = 0,
    val failCount: Int = 0,
    val needsReview: Boolean = false,
    val reviewDueAt: Long? = null,
    val reviewCount: Int = 0,
    val timeSpentMs: Long = 0,
    val lastPracticedAt: Long? = null,
    val schemaVersion: Int = 1,
    @Embedded val sync: SyncColumns,
)
