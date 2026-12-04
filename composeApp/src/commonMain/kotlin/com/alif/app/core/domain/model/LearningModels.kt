package com.alif.app.core.domain.model

/** Lesson step; [id] is the lowercase value stored in Room/Firestore (`listen`, `say`, …). */
enum class LessonStep {
    LISTEN, SAY, WRITE, RESULT;

    val id: String get() = name.lowercase()

    companion object {
        fun fromId(id: String?): LessonStep? = entries.firstOrNull { it.id == id }
    }
}

data class LetterProgress(
    val glyph: String,
    val pronunciationScore: Int? = null,
    val handwritingScore: Int? = null,
    val attempts: Int = 0,
    val needsReview: Boolean = false,
    val mastered: Boolean = false,
) {
    /** Brief: pronunciation 50% + handwriting 50%. */
    val overall: Int? get() = if (pronunciationScore != null && handwritingScore != null)
        (pronunciationScore + handwritingScore) / 2 else null

    /** Mastery shown to the learner: the same 50/50 split, with a skill not tried yet counting as 0. */
    val masteryPercent: Int get() = masteryOf(pronunciationScore, handwritingScore)
}

/** Pronunciation 50% + handwriting 50%; a missing score counts as 0. */
fun masteryOf(pronunciation: Int?, handwriting: Int?): Int = ((pronunciation ?: 0) + (handwriting ?: 0)) / 2

data class Attempt(
    val glyph: String,
    val step: LessonStep,
    val score: Float,
    val passed: Boolean,
    val heard: String,
    val soundedLike: String?,
    val modelVersion: String,
    val scorerVersion: String,
    val createdAtMillis: Long,
    /** Phone-made UUID; the repository sets it on the first save so re-uploads never duplicate. */
    val attemptId: String? = null,
    val result: AttemptResult = if (passed) AttemptResult.PASS else AttemptResult.FAIL,
    val mode: ScoringMode = ScoringMode.NAME,
    val attemptNo: Int = 1,
    val countsAsTry: Boolean = true,
    val confidence: Float? = null,
    val recordingMs: Long? = null,
    val inferenceMs: Long? = null,
    val strokeCount: Int? = null,
    val tracingCoverage: Float? = null,
    val startPointOk: Boolean? = null,
    val directionOk: Boolean? = null,
    val timeSpentMs: Long = 0,
    val teacher: Teacher = Teacher.Default,
    val responseKeys: List<String> = emptyList(),
)

/** The learner's profile (onboarding answers + settings). `null` = not answered yet. */
data class UserProfile(
    val teachingLanguage: TeachingLanguage = TeachingLanguage.Default,
    val addressAs: AddressAs? = null,
    val ageGroup: AgeGroup? = null,
    val onboarded: Boolean = false,
    val teacher: Teacher = Teacher.Default,
    val voiceSpeed: VoiceSpeed = VoiceSpeed.NORMAL,
    /** From the Google account (read-only in the app). */
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
) {
    /** "Rafi Uddin" → "Rafi"; `null` when the account has no name. */
    val firstName: String? get() = displayName?.trim()?.substringBefore(' ')?.takeIf { it.isNotEmpty() }
}

/** How Noor addresses the learner. [id] is the schema `gender` value. */
enum class AddressAs(val id: String) {
    FEMALE("female"),
    MALE("male"),
    PREFER_NOT_TO_SAY("prefer_not_to_say");

    companion object {
        fun fromId(id: String?): AddressAs? = entries.firstOrNull { it.id == id }
    }
}
