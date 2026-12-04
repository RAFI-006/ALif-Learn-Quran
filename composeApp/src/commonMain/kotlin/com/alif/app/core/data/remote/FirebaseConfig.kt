package com.alif.app.core.data.remote

/** Firebase settings shared by dev (`alif-dev`) and production. */
object FirebaseConfig {
    /** ALIF data lives in the named database `alif`; never `(default)`. */
    const val DATABASE_ID = "alif"

    /** Region of `getVoiceLine(s)`, `deleteAlifData`, `deleteAccount`. */
    const val FUNCTIONS_REGION = "us-central1"
}
