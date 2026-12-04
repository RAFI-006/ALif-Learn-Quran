package com.alif.app.core.data.local.db.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.alif.app.core.data.local.db.SyncColumns

/** (future) Mirrors `users/{uid}/sessions/{sessionId}` (schema §3.4). */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val sessionId: String,
    val uid: String,
    val chapterId: String,
    val letterIds: List<String> = emptyList(),
    val startedAt: Long,
    val endedAt: Long? = null,
    val durationMs: Long = 0,
    val attemptsCount: Int = 0,
    val lettersMastered: Int = 0,
    val appVersion: String,
    val platform: String,
    val schemaVersion: Int = 1,
    @Embedded val sync: SyncColumns,
)
