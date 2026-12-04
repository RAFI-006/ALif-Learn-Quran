package com.alif.app.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.alif.app.core.data.local.db.entity.PendingFeedbackEntity

/** (future) Feedback waiting for upload; a row is deleted once Firestore accepted it. */
@Dao
interface FeedbackDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: PendingFeedbackEntity)

    @Query("SELECT * FROM pending_feedback WHERE uid = :uid ORDER BY createdAt LIMIT :limit")
    suspend fun pending(uid: String, limit: Int): List<PendingFeedbackEntity>

    @Query("DELETE FROM pending_feedback WHERE feedbackId IN (:ids)")
    suspend fun delete(ids: List<String>)
}
