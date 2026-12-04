package com.alif.app.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.alif.app.core.data.local.db.entity.SessionEntity

/** (future) Learning sessions. */
@Dao
interface SessionDao {
    @Upsert
    suspend fun upsert(entity: SessionEntity)

    @Query("SELECT * FROM sessions WHERE uid = :uid AND syncState != 'synced' ORDER BY startedAt LIMIT :limit")
    suspend fun pending(uid: String, limit: Int): List<SessionEntity>

    @Query("UPDATE sessions SET syncState = 'synced', syncedAt = :syncedAt, syncError = NULL, syncAttempts = 0 WHERE sessionId IN (:ids)")
    suspend fun markSynced(ids: List<String>, syncedAt: Long)
}
