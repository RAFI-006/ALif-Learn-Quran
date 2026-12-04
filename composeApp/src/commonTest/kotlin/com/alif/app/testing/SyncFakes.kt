package com.alif.app.testing

import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.data.local.db.dao.AttemptDao
import com.alif.app.core.data.local.db.dao.ProfileDao
import com.alif.app.core.data.local.db.dao.ProgressDao
import com.alif.app.core.data.local.db.entity.AttemptEntity
import com.alif.app.core.data.local.db.entity.ProfileEntity
import com.alif.app.core.data.local.db.entity.ProgressEntity
import com.alif.app.core.data.remote.UserRemoteDataSource
import com.alif.app.core.data.remote.model.AttemptDoc
import com.alif.app.core.data.remote.model.ProgressDoc
import com.alif.app.core.data.remote.model.UserDoc
import com.alif.app.core.data.session.UserIdProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeUserIdProvider(uid: String) : UserIdProvider {
    override val uid: StateFlow<String> = MutableStateFlow(uid)
}

/** In-memory Firestore for one or more users. [failWrites] makes every write throw. */
class FakeUserRemote : UserRemoteDataSource {
    val profiles = mutableMapOf<String, UserDoc>()
    val progress = mutableMapOf<String, MutableMap<String, ProgressDoc>>()
    val attempts = mutableMapOf<String, MutableMap<String, AttemptDoc>>()
    var attemptWrites = 0
    var failWrites = false
    var calls = 0

    override suspend fun getProfile(uid: String): UserDoc? = profiles[uid].also { calls++ }

    override suspend fun putProfile(uid: String, doc: UserDoc) = write { profiles[uid] = doc }

    override suspend fun getAllProgress(uid: String): List<ProgressDoc> = progress[uid].orEmpty().values.toList().also { calls++ }

    override suspend fun putProgress(uid: String, docs: List<ProgressDoc>) =
        write { docs.forEach { progress.getOrPut(uid) { mutableMapOf() }[it.letterId] = it } }

    override suspend fun putAttempts(uid: String, docs: List<AttemptDoc>) = write {
        attemptWrites += docs.size
        docs.forEach { attempts.getOrPut(uid) { mutableMapOf() }[it.attemptId] = it }
    }

    private fun write(block: () -> Unit) {
        calls++
        if (failWrites) error("offline")
        block()
    }
}

class FakeProfileDao : ProfileDao {
    val rows = MutableStateFlow<Map<String, ProfileEntity>>(emptyMap())

    override fun observe(uid: String): Flow<ProfileEntity?> = rows.map { it[uid] }
    override suspend fun get(uid: String): ProfileEntity? = rows.value[uid]
    override suspend fun upsert(entity: ProfileEntity) = rows.update { it + (entity.uid to entity) }

    override suspend fun markSynced(uid: String, updatedAt: Long, syncedAt: Long) = change(uid) {
        if (sync.updatedAt != updatedAt) this else copy(sync = sync.copy(syncState = SyncState.SYNCED, syncedAt = syncedAt, syncError = null, syncAttempts = 0))
    }

    override suspend fun markFailed(uid: String, error: String?) = change(uid) {
        copy(sync = sync.copy(syncState = SyncState.FAILED, syncError = error, syncAttempts = sync.syncAttempts + 1))
    }

    private fun change(uid: String, block: ProfileEntity.() -> ProfileEntity) =
        rows.update { map -> map[uid]?.let { map + (uid to it.block()) } ?: map }
}

class FakeProgressDao : ProgressDao {
    val rows = MutableStateFlow<Map<Pair<String, String>, ProgressEntity>>(emptyMap())

    override fun observeAll(uid: String): Flow<List<ProgressEntity>> = rows.map { m -> m.values.filter { it.uid == uid } }
    override fun observe(uid: String, letterId: String): Flow<ProgressEntity?> = rows.map { it[uid to letterId] }
    override suspend fun get(uid: String, letterId: String): ProgressEntity? = rows.value[uid to letterId]
    override suspend fun all(uid: String): List<ProgressEntity> = rows.value.values.filter { it.uid == uid }
    override suspend fun upsert(entity: ProgressEntity) = rows.update { it + ((entity.uid to entity.letterId) to entity) }
    override suspend fun upsertAll(entities: List<ProgressEntity>) = entities.forEach { upsert(it) }

    override suspend fun markSynced(uid: String, letterId: String, updatedAt: Long, syncedAt: Long) = change(uid, letterId) {
        if (sync.updatedAt != updatedAt) this else copy(sync = sync.copy(syncState = SyncState.SYNCED, syncedAt = syncedAt, syncError = null, syncAttempts = 0))
    }

    override suspend fun markFailed(uid: String, letterIds: List<String>, error: String?) = letterIds.forEach { id ->
        change(uid, id) { copy(sync = sync.copy(syncState = SyncState.FAILED, syncError = error, syncAttempts = sync.syncAttempts + 1)) }
    }

    private fun change(uid: String, letterId: String, block: ProgressEntity.() -> ProgressEntity) =
        rows.update { map -> map[uid to letterId]?.let { map + ((uid to letterId) to it.block()) } ?: map }
}

/** [loseNextMarkSynced] simulates the app dying after the upload but before Room was updated. */
class FakeAttemptDao : AttemptDao {
    val rows = MutableStateFlow<Map<String, AttemptEntity>>(emptyMap())
    var loseNextMarkSynced = false

    override suspend fun insert(entity: AttemptEntity) = rows.update { if (entity.attemptId in it) it else it + (entity.attemptId to entity) }
    override suspend fun insertAll(entities: List<AttemptEntity>) = entities.forEach { insert(it) }
    override fun observeCreatedAt(uid: String): Flow<List<Long>> = rows.map { m -> m.values.filter { it.uid == uid }.map { it.createdAt } }
    override suspend fun forLetter(uid: String, letterId: String) = rows.value.values.filter { it.uid == uid && it.letterId == letterId }

    override suspend fun pending(uid: String, limit: Int): List<AttemptEntity> =
        rows.value.values.filter { it.uid == uid && it.sync.syncState != SyncState.SYNCED }.sortedBy { it.createdAt }.take(limit)

    override suspend fun markSynced(ids: List<String>, syncedAt: Long) {
        if (loseNextMarkSynced) {
            loseNextMarkSynced = false
            error("app killed")
        }
        change(ids) { copy(sync = sync.copy(syncState = SyncState.SYNCED, syncedAt = syncedAt, syncError = null, syncAttempts = 0)) }
    }

    override suspend fun markFailed(ids: List<String>, error: String?) =
        change(ids) { copy(sync = sync.copy(syncState = SyncState.FAILED, syncError = error, syncAttempts = sync.syncAttempts + 1)) }

    private fun change(ids: List<String>, block: AttemptEntity.() -> AttemptEntity) =
        rows.update { map -> map + ids.mapNotNull { id -> map[id]?.let { id to it.block() } } }
}
