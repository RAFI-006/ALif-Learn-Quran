package com.alif.app.core.data.local.db.entity

import androidx.room.Entity

/** Local index of downloaded teacher lines (schema §4, §6). No Firestore mirror. */
@Entity(tableName = "voice_cache", primaryKeys = ["teacherId", "lang", "key"])
data class VoiceCacheEntity(
    val teacherId: String,
    val lang: String,
    val key: String,
    /** Exact text the file was made from; a different text in `response_lines` means stale. */
    val text: String,
    val hash: String,
    val filePath: String,
    val bytes: Long,
    val downloadedAt: Long,
    val lastPlayedAt: Long? = null,
)
