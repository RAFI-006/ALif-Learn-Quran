package com.alif.app.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction

/** Moves or clears one user's rows across `profile`, `progress`, `attempts` and `sessions` at once. */
@Dao
interface UserDataDao {
    @Query("SELECT COUNT(*) FROM profile WHERE uid = :uid")
    suspend fun profileCount(uid: String): Int

    @Query("UPDATE profile SET uid = :to WHERE uid = :from")
    suspend fun moveProfile(from: String, to: String)

    @Query("UPDATE progress SET uid = :to WHERE uid = :from")
    suspend fun moveProgress(from: String, to: String)

    @Query("UPDATE attempts SET uid = :to WHERE uid = :from")
    suspend fun moveAttempts(from: String, to: String)

    @Query("UPDATE sessions SET uid = :to WHERE uid = :from")
    suspend fun moveSessions(from: String, to: String)

    @Query("DELETE FROM profile WHERE uid = :uid")
    suspend fun deleteProfile(uid: String)

    @Query("DELETE FROM progress WHERE uid = :uid")
    suspend fun deleteProgress(uid: String)

    @Query("DELETE FROM attempts WHERE uid = :uid")
    suspend fun deleteAttempts(uid: String)

    @Query("DELETE FROM sessions WHERE uid = :uid")
    suspend fun deleteSessions(uid: String)

    /**
     * Gives the rows made before sign-in ([from]) to the signed-in user ([to]), unless this phone
     * already has that user's profile. Returns `true` if rows were moved.
     */
    @Transaction
    suspend fun claim(from: String, to: String): Boolean {
        if (profileCount(to) > 0) return false
        moveProfile(from, to)
        moveProgress(from, to)
        moveAttempts(from, to)
        moveSessions(from, to)
        return true
    }

    /** Sign-out / data deletion: the user's tables only. Content caches stay (schema §5). */
    @Transaction
    suspend fun clear(uid: String) {
        deleteProfile(uid)
        deleteProgress(uid)
        deleteAttempts(uid)
        deleteSessions(uid)
    }
}
