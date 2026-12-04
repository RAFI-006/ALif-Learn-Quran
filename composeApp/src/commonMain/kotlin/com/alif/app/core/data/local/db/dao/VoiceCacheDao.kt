package com.alif.app.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.alif.app.core.data.local.db.entity.VoiceCacheEntity

@Dao
interface VoiceCacheDao {
    @Query("SELECT * FROM voice_cache WHERE teacherId = :teacherId AND lang = :lang AND `key` = :key")
    suspend fun get(teacherId: String, lang: String, key: String): VoiceCacheEntity?

    @Query("SELECT * FROM voice_cache WHERE teacherId = :teacherId AND lang = :lang")
    suspend fun all(teacherId: String, lang: String): List<VoiceCacheEntity>

    @Upsert
    suspend fun upsert(entity: VoiceCacheEntity)

    @Query("UPDATE voice_cache SET lastPlayedAt = :at WHERE teacherId = :teacherId AND lang = :lang AND `key` = :key")
    suspend fun markPlayed(teacherId: String, lang: String, key: String, at: Long)

    @Query("DELETE FROM voice_cache WHERE teacherId = :teacherId AND lang = :lang AND `key` = :key")
    suspend fun delete(teacherId: String, lang: String, key: String)
}
