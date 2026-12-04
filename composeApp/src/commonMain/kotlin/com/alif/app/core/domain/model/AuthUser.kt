package com.alif.app.core.domain.model

/** The signed-in Firebase user. [providers] are schema `authProviders` (`google`, `apple`). */
data class AuthUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val photoUrl: String?,
    val providers: List<String>,
)
