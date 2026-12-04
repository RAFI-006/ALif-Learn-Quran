package com.alif.app.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.alif.app.core.data.local.db.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile WHERE uid = :uid")
    fun observe(uid: String): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE uid = :uid")
    suspend fun get(uid: String): ProfileEntity?

    @Upsert
    suspend fun upsert(entity: ProfileEntity)

    /** Only marks the row synced if it didn't change again while uploading. */
    @Query("UPDATE profile SET syncState = 'synced', syncedAt = :syncedAt, syncError = NULL, syncAttempts = 0 WHERE uid = :uid AND updatedAt = :updatedAt")
    suspend fun markSynced(uid: String, updatedAt: Long, syncedAt: Long)

    @Query("UPDATE profile SET syncState = 'failed', syncError = :error, syncAttempts = syncAttempts + 1 WHERE uid = :uid")
    suspend fun markFailed(uid: String, error: String?)
}
