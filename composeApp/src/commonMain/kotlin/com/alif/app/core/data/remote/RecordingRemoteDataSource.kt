package com.alif.app.core.data.remote

/** Firebase Storage for beta voice collection. Upload only: the rules forbid reading or deleting. */
interface RecordingRemoteDataSource {
    suspend fun uploadWav(storagePath: String, bytes: ByteArray)
}
