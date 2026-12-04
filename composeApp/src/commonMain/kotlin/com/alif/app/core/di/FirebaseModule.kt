package com.alif.app.core.di

import com.alif.app.core.data.remote.FirebaseConfig
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.app
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.FirebaseFirestore
import dev.gitlive.firebase.firestore.firestore
import dev.gitlive.firebase.firestore.firestoreSettings
import dev.gitlive.firebase.firestore.memoryCacheSettings
import dev.gitlive.firebase.functions.functions
import dev.gitlive.firebase.storage.storage
import org.koin.dsl.module

/** Firebase SDK singletons. Only repositories use them; UI and ViewModels never do. */
val firebaseModule = module {
    single { Firebase.auth }
    single { alifFirestore() }
    single { Firebase.functions(FirebaseConfig.FUNCTIONS_REGION) }
    single { Firebase.storage }
}

/**
 * The named database `alif`, with a memory-only cache: Room is the source of truth, so Firestore
 * offline persistence stays off.
 */
private fun alifFirestore(): FirebaseFirestore =
    Firebase.firestore(Firebase.app, FirebaseConfig.DATABASE_ID).apply {
        settings = firestoreSettings { cacheSettings = memoryCacheSettings {} }
    }
