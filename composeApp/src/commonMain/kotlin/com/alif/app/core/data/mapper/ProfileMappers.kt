package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.SyncColumns
import com.alif.app.core.data.local.db.entity.ProfileEntity
import com.alif.app.core.data.remote.model.UserDoc
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.AuthUser
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.model.VoiceSpeed
import com.alif.app.core.platform.DeviceInfo
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.datetime.TimeZone

fun ProfileEntity.toDomain() = UserProfile(
    teachingLanguage = TeachingLanguage.fromCode(teacherLanguage) ?: TeachingLanguage.Default,
    addressAs = AddressAs.fromId(gender),
    ageGroup = AgeGroup.fromId(ageGroup),
    onboarded = onboardingCompleted,
    teacher = Teacher.fromId(teacherId) ?: Teacher.Default,
    voiceSpeed = VoiceSpeed.fromId(voiceSpeed),
    displayName = displayName,
    email = email,
    photoUrl = photoUrl,
)

/** For upload with `set(merge = true)`. Firestore sets [UserDoc.syncedAt] itself. */
fun ProfileEntity.toDoc() = UserDoc(
    uid = uid, displayName = displayName, email = email, photoUrl = photoUrl, authProviders = authProviders,
    appLanguage = appLanguage, teacherLanguage = teacherLanguage, gender = gender, ageGroup = ageGroup,
    isMinor = isMinor, teacherId = teacherId, onboardingCompleted = onboardingCompleted,
    onboardingStep = onboardingStep, onboardingCompletedAt = onboardingCompletedAt.toTimestampOrNull(),
    currentChapterId = currentChapterId, currentLetterId = currentLetterId, totalPracticeMs = totalPracticeMs,
    lettersMastered = lettersMastered, streakCurrent = streakCurrent, streakLongest = streakLongest,
    lastActiveDate = lastActiveDate, dailyGoalMinutes = dailyGoalMinutes, timeZone = timeZone,
    reminderEnabled = reminderEnabled, reminderTime = reminderTime, appearance = appearance, textSize = textSize,
    voiceSpeed = voiceSpeed, soundEffects = soundEffects, notificationsOptIn = notificationsOptIn,
    analyticsOptIn = analyticsOptIn, marketingOptIn = marketingOptIn, voiceDonationOptIn = voiceDonationOptIn,
    voiceDonationOptInAt = voiceDonationOptInAt.toTimestampOrNull(), privacyPolicyVersion = privacyPolicyVersion,
    termsVersion = termsVersion, referralCode = referralCode, firstSeenApp = firstSeenApp,
    createdAt = createdAt.toTimestamp(), updatedAt = sync.updatedAt.toTimestamp(),
    lastLoginAt = lastLoginAt.toTimestampOrNull(), appVersion = appVersion, platform = platform,
    schemaVersion = schemaVersion, syncedAt = Timestamp.ServerTimestamp,
)

/** A profile downloaded from Firestore: already synced. Missing times fall back to [now]. */
fun UserDoc.toEntity(now: Long): ProfileEntity {
    val updated = updatedAt.toMillisOrNull() ?: now
    return ProfileEntity(
        uid = uid, displayName = displayName, email = email, photoUrl = photoUrl, authProviders = authProviders,
        appLanguage = appLanguage, teacherLanguage = teacherLanguage, gender = gender, ageGroup = ageGroup,
        isMinor = isMinor, teacherId = teacherId, onboardingCompleted = onboardingCompleted,
        onboardingStep = onboardingStep, onboardingCompletedAt = onboardingCompletedAt.toMillisOrNull(),
        currentChapterId = currentChapterId, currentLetterId = currentLetterId, totalPracticeMs = totalPracticeMs,
        lettersMastered = lettersMastered, streakCurrent = streakCurrent, streakLongest = streakLongest,
        lastActiveDate = lastActiveDate, dailyGoalMinutes = dailyGoalMinutes, timeZone = timeZone,
        reminderEnabled = reminderEnabled, reminderTime = reminderTime, appearance = appearance, textSize = textSize,
        voiceSpeed = voiceSpeed, soundEffects = soundEffects, notificationsOptIn = notificationsOptIn,
        analyticsOptIn = analyticsOptIn, marketingOptIn = marketingOptIn, voiceDonationOptIn = voiceDonationOptIn,
        voiceDonationOptInAt = voiceDonationOptInAt.toMillisOrNull(), privacyPolicyVersion = privacyPolicyVersion,
        termsVersion = termsVersion, referralCode = referralCode, firstSeenApp = firstSeenApp,
        createdAt = createdAt.toMillisOrNull() ?: now, lastLoginAt = lastLoginAt.toMillisOrNull(),
        appVersion = appVersion, platform = platform, schemaVersion = schemaVersion,
        sync = SyncColumns.synced(updatedAt = updated, now = now),
    )
}

/** A fresh local profile, waiting for upload. */
fun newProfile(uid: String, device: DeviceInfo, now: Long) = ProfileEntity(
    uid = uid,
    timeZone = TimeZone.currentSystemDefault().id,
    appVersion = device.appVersion,
    platform = device.platform,
    createdAt = now,
    sync = SyncColumns.pending(now),
)

/** Copies the account details from sign-in; keeps what we had where the provider gives nothing. */
fun ProfileEntity.withAuthUser(user: AuthUser, now: Long) = copy(
    displayName = user.displayName ?: displayName,
    email = user.email ?: email,
    photoUrl = user.photoUrl ?: photoUrl,
    authProviders = (authProviders + user.providers).distinct(),
    lastLoginAt = now,
    sync = sync.touched(now),
)
