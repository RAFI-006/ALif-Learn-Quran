package com.alif.app.core.data.remote.model

import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

/** `config/manifest` (schema §3.9). A `null` URL = use the copy bundled in the app. */
@Serializable
data class ManifestDoc(
    val manifestVersion: Int = 0,
    val model: ManifestItemDoc? = null,
    val modelMeta: ManifestItemDoc? = null,
    val scorer: ManifestItemDoc? = null,
    val avatars: Map<String, AvatarDoc> = emptyMap(),
    val responses: Map<String, Int> = emptyMap(),
    val updatedAt: Timestamp? = null,
)

@Serializable
data class ManifestItemDoc(
    val version: String = "",
    val url: String? = null,
    val sha256: String? = null,
    val sizeBytes: Long? = null,
    val minAppVersion: String? = null,
)

@Serializable
data class AvatarDoc(
    val rigVersion: Int = 1,
    val rigUrl: String? = null,
    val behaviorsVersion: Int = 1,
    val behaviorsUrl: String? = null,
)
