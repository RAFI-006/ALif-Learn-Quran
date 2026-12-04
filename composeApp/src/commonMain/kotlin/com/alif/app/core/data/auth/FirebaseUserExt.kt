package com.alif.app.core.data.auth

import com.alif.app.core.domain.model.AuthUser
import dev.gitlive.firebase.auth.FirebaseUser

/** Firebase provider ids → schema `authProviders` values. */
private val providerIds = mapOf("google.com" to "google", "apple.com" to "apple")

fun FirebaseUser.toAuthUser() = AuthUser(
    uid = uid,
    displayName = displayName,
    email = email,
    photoUrl = photoURL,
    providers = providerData.mapNotNull { providerIds[it.providerId] }.distinct(),
)
