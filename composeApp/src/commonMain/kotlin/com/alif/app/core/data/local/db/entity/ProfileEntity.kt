package com.alif.app.core.data.local.db.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.alif.app.core.data.local.db.SyncColumns
import com.alif.app.core.domain.model.LetterIds
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.VoiceSpeed

/** Mirrors `users/{uid}` (schema §3.1). Times are epoch millis (UTC). (future) fields are nullable/defaulted. */
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val uid: String,
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
    val authProviders: List<String> = emptyList(),
    val appLanguage: String = TeachingLanguage.Default.code,
    val teacherLanguage: String = TeachingLanguage.ENGLISH.code,
    val gender: String? = null,
    val ageGroup: String? = null,
    val isMinor: Boolean = true,
    val teacherId: String = Teacher.Default.id,
    val onboardingCompleted: Boolean = false,
    val onboardingStep: String? = null,
    val onboardingCompletedAt: Long? = null,
    val currentChapterId: String = LetterIds.CHAPTER_1,
    val currentLetterId: String? = null,
    val totalPracticeMs: Long = 0,
    val lettersMastered: Int = 0,
    val streakCurrent: Int = 0,
    val streakLongest: Int = 0,
    val lastActiveDate: String? = null,
    val dailyGoalMinutes: Int? = null,
    val timeZone: String = "UTC",
    val reminderEnabled: Boolean = false,
    val reminderTime: String? = null,
    val appearance: String = "system",
    val textSize: String = "default",
    val voiceSpeed: String = VoiceSpeed.NORMAL.id,
    val soundEffects: Boolean = true,
    val notificationsOptIn: Boolean = false,
    val analyticsOptIn: Boolean = false,
    val marketingOptIn: Boolean = false,
    val voiceDonationOptIn: Boolean = false,
    val voiceDonationOptInAt: Long? = null,
    val privacyPolicyVersion: String? = null,
    val termsVersion: String? = null,
    /** Server-written only (future); read from Firestore, never uploaded. */
    val subscriptionPlan: String? = null,
    val subscriptionStatus: String? = null,
    val subscriptionExpiresAt: Long? = null,
    val referralCode: String? = null,
    val firstSeenApp: String = "alif",
    val createdAt: Long,
    val lastLoginAt: Long? = null,
    val appVersion: String = "",
    val platform: String = "",
    val schemaVersion: Int = 1,
    @Embedded val sync: SyncColumns,
)
