package com.alif.app.core.data.remote.model

import com.alif.app.core.common.AppConfig
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

/** `config/app` (schema §3.8). Read-only for apps. Defaults = the MVP values. */
@Serializable
data class AppConfigDoc(
    val unlockThreshold: Int = AppConfig.UNLOCK_THRESHOLD,
    val minSkillScore: Int = AppConfig.SKILL_MINIMUM,
    val pronunciationWeight: Double = AppConfig.PRONUNCIATION_WEIGHT,
    val handwritingWeight: Double = AppConfig.HANDWRITING_WEIGHT,
    val maxTriesBeforeContinue: Int = AppConfig.DEFAULT_MAX_TRIES,
    val nothingHeardCountsAsTry: Boolean = false,
    val passMark: Int = AppConfig.UNLOCK_THRESHOLD,
    val recordingMaxMs: Long = AppConfig.RECORDING_MAX_MS,
    val minSupportedAppVersion: String? = null,
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String? = null,
    val featureFlags: Map<String, Boolean> = emptyMap(),
    val updatedAt: Timestamp? = null,
)
