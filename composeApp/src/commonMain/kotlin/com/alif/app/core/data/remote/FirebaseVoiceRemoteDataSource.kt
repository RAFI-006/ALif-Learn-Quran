package com.alif.app.core.data.remote

import com.alif.app.core.data.remote.model.VoiceLineDto
import com.alif.app.core.data.remote.model.VoiceLineRequest
import com.alif.app.core.data.remote.model.VoiceLinesDto
import com.alif.app.core.data.remote.model.VoiceLinesRequest
import dev.gitlive.firebase.functions.FirebaseFunctions
import dev.gitlive.firebase.storage.FirebaseStorage

class FirebaseVoiceRemoteDataSource(
    private val functions: FirebaseFunctions,
    private val storage: FirebaseStorage,
) : VoiceRemoteDataSource {

    override suspend fun getVoiceLine(teacherId: String, lang: String, key: String): VoiceLineDto =
        functions.httpsCallable(GET_VOICE_LINE)
            .invoke(VoiceLineRequest.serializer(), VoiceLineRequest(teacherId, lang, key))
            .data(VoiceLineDto.serializer())

    override suspend fun getVoiceLines(teacherId: String, lang: String, keys: List<String>): VoiceLinesDto =
        functions.httpsCallable(GET_VOICE_LINES)
            .invoke(VoiceLinesRequest.serializer(), VoiceLinesRequest(teacherId, lang, keys))
            .data(VoiceLinesDto.serializer())

    override suspend fun downloadUrl(storagePath: String): String = storage.reference(storagePath).getDownloadUrl()

    private companion object {
        const val GET_VOICE_LINE = "getVoiceLine"
        const val GET_VOICE_LINES = "getVoiceLines"
    }
}
