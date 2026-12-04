package com.alif.app.core.audio

/**
 * Short UI sounds around the mic (bundled in `files/sounds`, made by `scripts/make_earcons.py`).
 * They are app sounds, never the learner's voice.
 */
enum class Earcon(val resourcePath: String) {
    /** Rising chime: the mic is about to listen. */
    LISTEN_START("files/sounds/listen_start.wav"),

    /** Falling chime: the mic has stopped listening. */
    LISTEN_END("files/sounds/listen_end.wav"),
}

interface EarconPlayer {
    /** Plays [earcon] and returns when it ends. Never throws: a missing chime must not stop the lesson. */
    suspend fun play(earcon: Earcon)
}
