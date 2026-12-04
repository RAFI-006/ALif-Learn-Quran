package com.alif.app.core.data.local.db.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.alif.app.core.data.local.db.SyncColumns

/** (future) Queued `feedback/{feedbackId}` (schema §3.10). Create-only for users. */
@Entity(tableName = "pending_feedback")
data class PendingFeedbackEntity(
    @PrimaryKey val feedbackId: String,
    val uid: String,
    val category: String,
    val message: String,
    val letterId: String? = null,
    val appVersion: String,
    val platform: String,
    val deviceModel: String? = null,
    val createdAt: Long,
    @Embedded val sync: SyncColumns,
)
