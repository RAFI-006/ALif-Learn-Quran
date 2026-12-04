package com.alif.app.core.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** `config/app` (schema §3.8), one row. */
@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val unlockThreshold: Int,
    val minSkillScore: Int,
    val pronunciationWeight: Double,
    val handwritingWeight: Double,
    val maxTriesBeforeContinue: Int,
    val nothingHeardCountsAsTry: Boolean,
    val passMark: Int,
    val recordingMaxMs: Long,
    val minSupportedAppVersion: String? = null,
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String? = null,
    val featureFlags: Map<String, Boolean> = emptyMap(),
    val updatedAt: Long? = null,
    val fetchedAt: Long,
) {
    companion object { const val SINGLE_ROW_ID = 1 }
}
