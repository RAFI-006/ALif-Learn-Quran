package com.alif.app.core.data.remote

import com.alif.app.core.data.remote.model.AppConfigDoc
import com.alif.app.core.data.remote.model.ManifestDoc
import com.alif.app.core.data.remote.model.ResponsesDoc
import dev.gitlive.firebase.firestore.DocumentReference
import dev.gitlive.firebase.firestore.FirebaseFirestore
import kotlinx.serialization.DeserializationStrategy

class FirestoreContentRemoteDataSource(private val firestore: FirebaseFirestore) : ContentRemoteDataSource {

    override suspend fun getAppConfig(): AppConfigDoc? = read(config(APP), AppConfigDoc.serializer())

    override suspend fun getManifest(): ManifestDoc? = read(config(MANIFEST), ManifestDoc.serializer())

    override suspend fun getResponses(lang: String): ResponsesDoc? =
        read(firestore.collection(RESPONSES).document(lang), ResponsesDoc.serializer())

    private fun config(name: String) = firestore.collection(CONFIG).document(name)

    private suspend fun <T> read(ref: DocumentReference, strategy: DeserializationStrategy<T>): T? =
        ref.get().takeIf { it.exists }?.data(strategy)

    private companion object {
        const val CONFIG = "config"
        const val APP = "app"
        const val MANIFEST = "manifest"
        const val RESPONSES = "responses"
    }
}
