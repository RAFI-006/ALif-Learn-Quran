package com.alif.app.core.domain.model

/**
 * The teachers. [id] is the teacher identity stored in Room/Firestore and sent to the voice-line
 * functions (`noor` | `khurram`). [rigId] is only the avatar rig file in `files/avatars/<rigId>.json`.
 */
enum class Teacher(val id: String, val rigId: String) {
    NOOR("noor", "girl"),
    KHURRAM("khurram", "boy");

    companion object {
        fun fromId(id: String?): Teacher? = entries.firstOrNull { it.id == id }

        val Default = NOOR

        /** The teacher picked by the onboarding gender answer: boys learn with Khurram, everyone else with Noor. */
        fun forLearner(addressAs: AddressAs?): Teacher = when (addressAs) {
            AddressAs.MALE -> KHURRAM
            AddressAs.FEMALE, AddressAs.PREFER_NOT_TO_SAY, null -> Default
        }
    }
}
