package com.alif.app.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.alif.app.core.data.local.db.entity.AttemptEntity
import kotlinx.coroutines.flow.Flow

/** Attempts are append-only: inserting an existing [AttemptEntity.attemptId] is ignored. */
@Dao
interface AttemptDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: AttemptEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<AttemptEntity>)

    @Query("SELECT createdAt FROM attempts WHERE uid = :uid")
    fun observeCreatedAt(uid: String): Flow<List<Long>>

    @Query("SELECT * FROM attempts WHERE uid = :uid AND letterId = :letterId ORDER BY createdAt")
    suspend fun forLetter(uid: String, letterId: String): List<AttemptEntity>

    @Query("SELECT * FROM attempts WHERE uid = :uid AND syncState != 'synced' ORDER BY createdAt LIMIT :limit")
    suspend fun pending(uid: String, limit: Int): List<AttemptEntity>

    @Query("UPDATE attempts SET syncState = 'synced', syncedAt = :syncedAt, syncError = NULL, syncAttempts = 0 WHERE attemptId IN (:ids)")
    suspend fun markSynced(ids: List<String>, syncedAt: Long)

    @Query("UPDATE attempts SET syncState = 'failed', syncError = :error, syncAttempts = syncAttempts + 1 WHERE attemptId IN (:ids)")
    suspend fun markFailed(ids: List<String>, error: String?)
}
