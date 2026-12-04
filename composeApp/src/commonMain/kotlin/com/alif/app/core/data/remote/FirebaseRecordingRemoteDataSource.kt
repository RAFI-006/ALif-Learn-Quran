package com.alif.app.core.data.remote

import dev.gitlive.firebase.storage.FirebaseStorage
import dev.gitlive.firebase.storage.storageMetadata

class FirebaseRecordingRemoteDataSource(private val storage: FirebaseStorage) : RecordingRemoteDataSource {

    override suspend fun uploadWav(storagePath: String, bytes: ByteArray) =
        storage.reference(storagePath).putData(bytes.toStorageData(), storageMetadata { contentType = WAV_TYPE })

    private companion object {
        /** `storage.rules` only accepts this content type under `recordings/`. */
        const val WAV_TYPE = "audio/wav"
    }
}
