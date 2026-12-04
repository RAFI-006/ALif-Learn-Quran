package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.SyncColumns
import com.alif.app.core.data.local.db.entity.ProfileEntity
import com.alif.app.core.platform.DeviceInfo

/** Sample rows shared by the mapper tests. Times are deliberately not whole seconds. */
internal object TestRows {
    const val UID = "user-1"
    const val NOW = 1_764_400_000_123L

    val device = DeviceInfo(appVersion = "1.0.0", platform = "android", deviceModel = "Pixel 7", osVersion = "16")

    val profile = ProfileEntity(
        uid = UID, displayName = "Rafi", email = "r@example.com", authProviders = listOf("google"),
        gender = "male", ageGroup = "25_39", isMinor = false, teacherId = "khurram", onboardingCompleted = true,
        onboardingStep = "age", onboardingCompletedAt = NOW - 5_555, timeZone = "Asia/Kolkata",
        voiceSpeed = "slow", createdAt = NOW - 99_999, lastLoginAt = NOW - 1, appVersion = "1.0.0",
        platform = "android", sync = SyncColumns.synced(updatedAt = NOW - 42, now = NOW),
    )
}
