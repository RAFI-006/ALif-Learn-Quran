package com.alif.app.core.data.remote.model

import dev.gitlive.firebase.firestore.BaseTimestamp
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

/**
 * `users/{uid}` (schema §3.1). The `subscription*` fields are deliberately missing: only the server
 * writes them, and the security rules reject any app write that contains them.
 */
@Serializable
data class UserDoc(
    val uid: String = "",
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
    val authProviders: List<String> = emptyList(),
    val appLanguage: String = "",
    val teacherLanguage: String = "",
    val gender: String? = null,
    val ageGroup: String? = null,
    val isMinor: Boolean = true,
    val teacherId: String = "",
    val onboardingCompleted: Boolean = false,
    val onboardingStep: String? = null,
    val onboardingCompletedAt: Timestamp? = null,
    val currentChapterId: String = "",
    val currentLetterId: String? = null,
    val totalPracticeMs: Long = 0,
    val lettersMastered: Int = 0,
    val streakCurrent: Int = 0,
    val streakLongest: Int = 0,
    val lastActiveDate: String? = null,
    val dailyGoalMinutes: Int? = null,
    val timeZone: String = "",
    val reminderEnabled: Boolean = false,
    val reminderTime: String? = null,
    val appearance: String = "",
    val textSize: String = "",
    val voiceSpeed: String = "",
    val soundEffects: Boolean = true,
    val notificationsOptIn: Boolean = false,
    val analyticsOptIn: Boolean = false,
    val marketingOptIn: Boolean = false,
    val voiceDonationOptIn: Boolean = false,
    val voiceDonationOptInAt: Timestamp? = null,
    val privacyPolicyVersion: String? = null,
    val termsVersion: String? = null,
    val referralCode: String? = null,
    val firstSeenApp: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
    val lastLoginAt: Timestamp? = null,
    val appVersion: String = "",
    val platform: String = "",
    val schemaVersion: Int = 1,
    /** Upload: `Timestamp.ServerTimestamp`. */
    val syncedAt: BaseTimestamp? = null,
)
