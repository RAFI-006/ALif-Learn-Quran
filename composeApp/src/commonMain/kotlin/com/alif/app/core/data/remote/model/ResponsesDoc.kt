package com.alif.app.core.data.remote.model

import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

/** `responses/{lang}` (schema §3.6): teacher lines as text, with `[tags]`. Read-only for apps. */
@Serializable
data class ResponsesDoc(
    val version: Int = 0,
    val lang: String = "",
    val updatedAt: Timestamp? = null,
    val lines: Map<String, String> = emptyMap(),
)
