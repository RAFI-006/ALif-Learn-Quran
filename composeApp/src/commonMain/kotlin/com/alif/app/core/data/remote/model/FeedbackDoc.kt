package com.alif.app.core.data.remote.model

import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

/** (future) `feedback/{feedbackId}` (schema §3.10). `status` is admin-only, so the app never sends it. */
@Serializable
data class FeedbackDoc(
    val feedbackId: String = "",
    val uid: String = "",
    val category: String = "",
    val message: String = "",
    val letterId: String? = null,
    val appVersion: String = "",
    val platform: String = "",
    val deviceModel: String? = null,
    val createdAt: Timestamp? = null,
)
