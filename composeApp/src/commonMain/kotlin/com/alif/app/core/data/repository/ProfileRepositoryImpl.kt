package com.alif.app.core.data.repository

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.runCatchingApp
import com.alif.app.core.data.local.db.dao.ProfileDao
import com.alif.app.core.data.local.db.entity.ProfileEntity
import com.alif.app.core.data.mapper.newProfile
import com.alif.app.core.data.mapper.toDomain
import com.alif.app.core.data.mapper.withAuthUser
import com.alif.app.core.data.session.UserIdProvider
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.repository.AuthRepository
import com.alif.app.core.domain.repository.ProfileRepository
import com.alif.app.core.platform.DeviceInfo
import com.alif.app.core.platform.currentTimeMillis
import com.alif.app.core.sync.SyncScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * The profile lives in Room (`profile`, schema §3.1) — the source of truth. Every change marks the row
 * `pending`; SyncManager uploads it. Callers never see the network.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileRepositoryImpl(
    private val dao: ProfileDao,
    private val users: UserIdProvider,
    private val auth: AuthRepository,
    private val device: DeviceInfo,
    private val sync: SyncScheduler,
) : ProfileRepository {

    override fun observeProfile(): Flow<UserProfile> =
        users.uid.flatMapLatest(dao::observe).map { it?.toDomain() ?: UserProfile() }

    override suspend fun getProfile(): AppResult<UserProfile> =
        runCatchingApp(::storageError) { dao.get(users.uid.value)?.toDomain() ?: UserProfile() }

    override suspend fun saveTeachingLanguage(language: TeachingLanguage): AppResult<Unit> =
        update { copy(teacherLanguage = language.code, onboardingStep = stepUnlessOnboarded(STEP_LANGUAGE)) }

    override suspend fun saveAddressAs(addressAs: AddressAs): AppResult<Unit> =
        update { copy(gender = addressAs.id, teacherId = Teacher.forLearner(addressAs).id, onboardingStep = stepUnlessOnboarded(STEP_GENDER)) }

    override suspend fun saveAgeGroup(ageGroup: AgeGroup?): AppResult<Unit> =
        update { copy(ageGroup = ageGroup?.id, isMinor = ageGroup?.isMinor ?: true, onboardingStep = stepUnlessOnboarded(STEP_AGE)) }

    override suspend fun saveTeacher(teacher: Teacher): AppResult<Unit> =
        update { copy(teacherId = teacher.id) }

    override suspend fun markOnboarded(): AppResult<Unit> =
        update { now -> copy(onboardingCompleted = true, onboardingCompletedAt = onboardingCompletedAt ?: now) }

    private suspend fun update(change: ProfileEntity.(now: Long) -> ProfileEntity): AppResult<Unit> =
        runCatchingApp(::storageError) {
            val now = currentTimeMillis()
            val current = dao.get(users.uid.value) ?: firstProfile(now)
            dao.upsert(current.change(now).copy(sync = current.sync.touched(now)))
            sync.requestSync()
        }

    /** First answer on this phone: a new profile, with the account details if already signed in. */
    private fun firstProfile(now: Long): ProfileEntity {
        val profile = newProfile(users.uid.value, device, now)
        return auth.currentUser.value?.let { profile.withAuthUser(it, now) } ?: profile
    }

    private companion object {
        const val STEP_LANGUAGE = "language"
        const val STEP_GENDER = "gender"
        const val STEP_AGE = "age"
    }
}

/** Edits from Profile after onboarding keep the finished step instead of rewinding it. */
private fun ProfileEntity.stepUnlessOnboarded(step: String): String? = if (onboardingCompleted) onboardingStep else step

private fun storageError(error: Throwable): AppError = AppError.Storage(error.message)
