package com.alif.app.core.data.remote

import com.alif.app.core.data.remote.model.AttemptDoc
import com.alif.app.core.data.remote.model.ProgressDoc
import com.alif.app.core.data.remote.model.UserDoc
import com.alif.app.core.sync.SyncConfig
import dev.gitlive.firebase.firestore.DocumentReference
import dev.gitlive.firebase.firestore.FirebaseFirestore
import kotlinx.serialization.SerializationStrategy

/** Firestore (database `alif`) implementation. Only the sync code calls it. */
class FirestoreUserRemoteDataSource(private val firestore: FirebaseFirestore) : UserRemoteDataSource {

    override suspend fun getProfile(uid: String): UserDoc? =
        user(uid).get().takeIf { it.exists }?.data(UserDoc.serializer())

    override suspend fun putProfile(uid: String, doc: UserDoc) =
        user(uid).set(UserDoc.serializer(), doc, merge = true)

    override suspend fun getAllProgress(uid: String): List<ProgressDoc> =
        user(uid).collection(PROGRESS).get().documents.map { it.data(ProgressDoc.serializer()) }

    override suspend fun putProgress(uid: String, docs: List<ProgressDoc>) =
        setAll(docs, ProgressDoc.serializer()) { user(uid).collection(PROGRESS).document(it.letterId) }

    override suspend fun putAttempts(uid: String, docs: List<AttemptDoc>) =
        setAll(docs, AttemptDoc.serializer()) { user(uid).collection(ATTEMPTS).document(it.attemptId) }

    private fun user(uid: String) = firestore.collection(USERS).document(uid)

    private suspend fun <T : Any> setAll(items: List<T>, strategy: SerializationStrategy<T>, ref: (T) -> DocumentReference) =
        items.chunked(SyncConfig.MAX_BATCH_WRITES).forEach { commit(it, strategy, ref) }

    private suspend fun <T : Any> commit(items: List<T>, strategy: SerializationStrategy<T>, ref: (T) -> DocumentReference) {
        val batch = firestore.batch()
        items.forEach { batch.set(ref(it), strategy, it, merge = true) }
        batch.commit()
    }

    private companion object {
        const val USERS = "users"
        const val PROGRESS = "progress"
        const val ATTEMPTS = "attempts"
    }
}
