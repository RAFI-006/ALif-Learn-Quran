package com.alif.app.core.domain.model

/**
 * Age group from onboarding; Noor uses it only to suggest a teaching pace. [id] is the schema
 * `ageGroup` value stored in Room/Firestore. Never a birth date.
 */
enum class AgeGroup(val id: String) {
    UNDER_13("under_13"),
    AGE_13_TO_17("13_17"),
    AGE_18_TO_24("18_24"),
    AGE_25_TO_39("25_39"),
    AGE_40_TO_59("40_59"),
    AGE_60_PLUS("60_plus"),
    PREFER_NOT_TO_SAY("prefer_not_to_say");

    /** Minors get no adult-only options; "prefer not to say" is treated as a minor (schema §3.1). */
    val isMinor: Boolean get() = this == UNDER_13 || this == AGE_13_TO_17 || this == PREFER_NOT_TO_SAY

    companion object {
        /** The age tiles on the onboarding screen ("prefer not to say" is its own button). */
        val tiles: List<AgeGroup> = entries - PREFER_NOT_TO_SAY

        fun fromId(id: String?): AgeGroup? = entries.firstOrNull { it.id == id }
    }
}
