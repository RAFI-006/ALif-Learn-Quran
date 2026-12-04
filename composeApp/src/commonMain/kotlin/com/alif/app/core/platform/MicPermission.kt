package com.alif.app.core.platform

/** Result of asking for the microphone. */
enum class MicAccess {
    GRANTED,

    /** Said no, but the system dialog can be shown again. */
    DENIED,

    /** The system won't ask any more; only the app's Settings page can turn it on. */
    BLOCKED,
}

/** Microphone permission. Platform implementations: androidMain (runtime permission), iosMain (AVAudioSession). */
interface MicPermission {
    fun isGranted(): Boolean

    /** Shows the system dialog if it can; returns at once when already granted. */
    suspend fun request(): MicAccess

    /** Opens this app's page in the system Settings. */
    fun openSettings()
}
