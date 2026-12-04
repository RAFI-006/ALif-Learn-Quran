package com.alif.app.core.data.repository

import com.alif.app.core.common.newId
import com.alif.app.core.data.local.db.dao.AttemptDao
import com.alif.app.core.data.local.db.dao.ProgressDao
import com.alif.app.core.data.mapper.toDomainOrNull
import com.alif.app.core.data.mapper.toEntity
import com.alif.app.core.data.mapper.updatedWith
import com.alif.app.core.data.session.UserIdProvider
import com.alif.app.core.domain.model.Attempt
import com.alif.app.core.domain.model.LetterIds
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.core.domain.repository.ProgressRepository
import com.alif.app.core.platform.DeviceInfo
import com.alif.app.core.platform.currentTimeMillis
import com.alif.app.core.sync.SyncScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/** Progress + attempts in Room, keyed by `letterId` (schema §9). The domain keeps using glyphs. */
@OptIn(ExperimentalCoroutinesApi::class)
class ProgressRepositoryImpl(
    private val progressDao: ProgressDao,
    private val attemptDao: AttemptDao,
    private val users: UserIdProvider,
    private val device: DeviceInfo,
    private val sync: SyncScheduler,
) : ProgressRepository {

    override fun observeAll(): Flow<List<LetterProgress>> =
        users.uid.flatMapLatest(progressDao::observeAll).map { rows -> rows.mapNotNull { it.toDomainOrNull() } }

    override fun observe(glyph: String): Flow<LetterProgress> =
        users.uid.flatMapLatest { progressDao.observe(it, LetterIds.idOf(glyph)) }.map { it?.toDomainOrNull() ?: LetterProgress(glyph) }

    override fun observeAttemptTimes(): Flow<List<Long>> = users.uid.flatMapLatest(attemptDao::observeCreatedAt)

    override suspend fun saveAttempt(attempt: Attempt) {
        attemptDao.insert(attempt.toEntity(users.uid.value, attempt.attemptId ?: newId(), device, currentTimeMillis()))
        sync.requestSync()
    }

    override suspend fun updateProgress(progress: LetterProgress) {
        val uid = users.uid.value
        val current = progressDao.get(uid, LetterIds.idOf(progress.glyph))
        progressDao.upsert(current.updatedWith(progress, uid, currentTimeMillis()))
        sync.requestSync()
    }
}
