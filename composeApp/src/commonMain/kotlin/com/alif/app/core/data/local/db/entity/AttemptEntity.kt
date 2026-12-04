package com.alif.app.core.data.local.db.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.alif.app.core.data.local.db.SyncColumns

/** Mirrors `users/{uid}/attempts/{attemptId}` (schema §3.2). Append-only. Never stores audio. */
@Entity(tableName = "attempts", indices = [Index("uid", "letterId"), Index("syncState")])
data class AttemptEntity(
    @PrimaryKey val attemptId: String,
    val uid: String,
    val sessionId: String? = null,
    val chapterId: String,
    val letterId: String,
    val letterChar: String,
    val lessonItemId: String? = null,
    val step: String,
    val mode: String,
    val attemptNo: Int,
    val countsAsTry: Boolean,
    val result: String,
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
    val teacherId: String,
    val responseKeys: List<String> = emptyList(),
    val misheardFlag: Boolean = false,
    val misheardAt: Long? = null,
    val modelVersion: String,
    val scorerVersion: String,
    val appVersion: String,
    val platform: String,
    val deviceModel: String? = null,
    val osVersion: String? = null,
    val createdAt: Long,
    val schemaVersion: Int = 1,
    @Embedded val sync: SyncColumns,
)
