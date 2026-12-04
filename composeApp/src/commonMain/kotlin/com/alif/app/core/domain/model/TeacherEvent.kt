package com.alif.app.core.domain.model

/**
 * Lesson moments the teacher reacts to. [key] is the event name in
 * `files/avatars/behaviors/chapter<N>.json`, which decides the face and motion for each one.
 */
enum class TeacherEvent(val key: String) {
    LESSON_START("lessonStart"),
    LEARNER_RECORDING("learnerRecording"),
    SCORING("scoring"),
    LETTER_PASSED("letterPassed"),
    LETTER_ACCENT("letterAccent"),
    LETTER_FAILED("letterFailed"),
    NOTHING_HEARD("nothingHeard"),
    LEARNER_WRITING("learnerWriting"),
    WRITING_PASSED("writingPassed"),
    WRITING_RETRY("writingRetry"),
    LETTER_MASTERED("letterMastered"),
    LESSON_RESULT("lessonResult"),

    /** A voice clip (or its caption, when offline) starts. */
    TEACHER_SPEAKING("teacherSpeaking"),

    /** The teacher finished the whole playlist. */
    TEACHER_DONE("teacherDone"),
}
