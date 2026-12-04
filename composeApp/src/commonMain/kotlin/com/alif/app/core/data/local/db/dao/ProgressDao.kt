package com.alif.app.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.alif.app.core.data.local.db.entity.ProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress WHERE uid = :uid")
    fun observeAll(uid: String): Flow<List<ProgressEntity>>

    @Query("SELECT * FROM progress WHERE uid = :uid AND letterId = :letterId")
    fun observe(uid: String, letterId: String): Flow<ProgressEntity?>

    @Query("SELECT * FROM progress WHERE uid = :uid AND letterId = :letterId")
    suspend fun get(uid: String, letterId: String): ProgressEntity?

    @Upsert
    suspend fun upsert(entity: ProgressEntity)

    @Upsert
    suspend fun upsertAll(entities: List<ProgressEntity>)

    @Query("SELECT * FROM progress WHERE uid = :uid")
    suspend fun all(uid: String): List<ProgressEntity>

    /** Only marks the row synced if it didn't change again while uploading. */
    @Query("UPDATE progress SET syncState = 'synced', syncedAt = :syncedAt, syncError = NULL, syncAttempts = 0 WHERE uid = :uid AND letterId = :letterId AND updatedAt = :updatedAt")
    suspend fun markSynced(uid: String, letterId: String, updatedAt: Long, syncedAt: Long)

    @Query("UPDATE progress SET syncState = 'failed', syncError = :error, syncAttempts = syncAttempts + 1 WHERE uid = :uid AND letterId IN (:letterIds)")
    suspend fun markFailed(uid: String, letterIds: List<String>, error: String?)
}
