package com.alif.app.core.common

/** App-wide constants. Move secrets/URLs to build config per environment later. */
object AppConfig {
    /** Versions bundled in the app. The model URL + sha256 come from `config/manifest` (schema §3.9). */
    const val MODEL_VERSION = "alif-phoneme-1.1.0"
    const val SCORER_VERSION = "alif-letter-1.1-family"
    const val UNLOCK_THRESHOLD = 80

    /** Brief: recommended minimum in each skill (pronunciation, handwriting) on top of the 80% overall. */
    const val SKILL_MINIMUM = 70

    /** Fallback until the scorer JSON is loaded (`max_tries_before_continue`). */
    const val DEFAULT_MAX_TRIES = 3

    /** `config/app` defaults until the server copy is fetched (schema §3.8). */
    const val PRONUNCIATION_WEIGHT = 0.5
    const val HANDWRITING_WEIGHT = 0.5
    const val RECORDING_MAX_MS = 3000L

    /** Pause after a mic chime ends, so its tail in the speaker never reaches the mic. */
    const val EARCON_SETTLE_MS = 80L

    /** Sign-out waits this long for the final upload; offline, Firestore writes never finish on their own. */
    const val SIGN_OUT_UPLOAD_TIMEOUT_MS = 8_000L

    /** Link shared by "Invite friends". TODO: switch to a referral link per learner once referrals exist. */
    const val INVITE_URL = "https://play.google.com/store/apps/details?id=in.inblocks.alif"
}
