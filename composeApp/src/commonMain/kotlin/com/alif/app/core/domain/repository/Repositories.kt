package com.alif.app.core.domain.repository

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.AuthUser
import com.alif.app.core.domain.model.Attempt
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Shared repository contracts (Dependency Inversion: features depend on these interfaces,
 * data/ implements them). Local storage is the single source of truth (offline first).
 */
interface ProgressRepository {
    fun observeAll(): Flow<List<LetterProgress>>
    fun observe(glyph: String): Flow<LetterProgress>

    /** When each pronunciation attempt was made (epoch millis): streaks and practice counts. */
    fun observeAttemptTimes(): Flow<List<Long>>
    suspend fun saveAttempt(attempt: Attempt)
    suspend fun updateProgress(progress: LetterProgress)
}

/**
 * The learner's onboarding answers. Today: saved on the phone only. When the backend arrives, the
 * implementation adds a remote source + sync behind these same calls; use cases and screens don't change.
 */
interface ProfileRepository {
    fun observeProfile(): Flow<UserProfile>
    suspend fun getProfile(): AppResult<UserProfile>
    suspend fun saveTeachingLanguage(language: TeachingLanguage): AppResult<Unit>
    suspend fun saveAddressAs(addressAs: AddressAs): AppResult<Unit>
    suspend fun saveAgeGroup(ageGroup: AgeGroup?): AppResult<Unit>
    suspend fun saveTeacher(teacher: Teacher): AppResult<Unit>
    suspend fun markOnboarded(): AppResult<Unit>
}

/** Firebase Auth (shared with the developer's other app). Apple sign-in comes later. */
interface AuthRepository {
    /** `null` = signed out. */
    val currentUser: StateFlow<AuthUser?>

    /** Google account picker → Firebase sign-in → this phone's rows are attached to the user. */
    suspend fun signInWithGoogle(): AppResult<AuthUser>

    /** [clearLocalData] = also delete this user's rows on the phone (only after a successful final upload). */
    suspend fun signOut(clearLocalData: Boolean): AppResult<Unit>
}
