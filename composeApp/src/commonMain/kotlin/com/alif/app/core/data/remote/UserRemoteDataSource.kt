package com.alif.app.core.data.remote

import com.alif.app.core.data.remote.model.AttemptDoc
import com.alif.app.core.data.remote.model.ProgressDoc
import com.alif.app.core.data.remote.model.UserDoc

/** `users/{uid}` and its subcollections in Firestore. Writes use `set(merge = true)` with the phone-made ids. */
interface UserRemoteDataSource {
    suspend fun getProfile(uid: String): UserDoc?
    suspend fun putProfile(uid: String, doc: UserDoc)
    suspend fun getAllProgress(uid: String): List<ProgressDoc>
    suspend fun putProgress(uid: String, docs: List<ProgressDoc>)
    suspend fun putAttempts(uid: String, docs: List<AttemptDoc>)
}
