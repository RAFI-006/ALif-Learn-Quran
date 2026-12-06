package com.alif.app.feature.lesson.presentation

import com.alif.app.core.common.AppConfig
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.domain.model.ArabicLetter
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeacherEvent
import com.alif.app.core.domain.model.masteryOf
import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState

/**
 * Steps shown in this version. The teacher introduces the letter by voice at the start of SAY; a
 * separate LISTEN step comes back once its design exists.
 */
val LessonSteps: List<LessonStep> = listOf(LessonStep.SAY, LessonStep.WRITE, LessonStep.RESULT)

/** The microphone, from the learner's point of view. */
enum class MicStatus { PREPARING, UNAVAILABLE, IDLE, RECORDING, SCORING }

/** The short line under the mic. */
enum class SayHint { TAP_AND_SAY, PREPARING, UNAVAILABLE, LISTENING, CHECKING, ATTEMPT, PASSED }

/** The main button on the Result step. */
enum class ResultAction { NEXT_LETTER, FINISH_CHAPTER, PRACTISE_AGAIN }

/**
 * The teacher's caption. Most are app strings the UI translates; [Spoken] is the line she is saying
 * right now (from `responses/{lang}`, tags already stripped).
 */
sealed interface NoorLine {
    data class Spoken(val text: String) : NoorLine
    data class Welcome(val letterName: String) : NoorLine
    data object GettingReady : NoorLine
    data object CantListen : NoorLine
    data object Listening : NoorLine
    data object Checking : NoorLine
    data object Excellent : NoorLine
    data class Close(val glyph: String) : NoorLine
    data class SoundedLike(val glyph: String, val letterName: String) : NoorLine
    data object TryAgain : NoorLine
    data object NothingHeard : NoorLine
    data object PractiseLater : NoorLine
    data object WriteIntro : NoorLine
    data object WriteDemo : NoorLine
    data object WritingGood : NoorLine
    data object WritingRetry : NoorLine
    data class Mastered(val letterName: String) : NoorLine
    data class KeepPractising(val letterName: String) : NoorLine
    data object SomethingWrong : NoorLine
    data object MicNeeded : NoorLine
}

/** One letter's lesson: Say → Write → Result, teacher on top, learner below (strict 50/50). */
data class LessonState(
    val letter: ArabicLetter = Alphabet.letters.first(),
    val nextLetter: ArabicLetter? = null,
    val letterCount: Int = Alphabet.letters.size,
    val teacher: Teacher = Teacher.Default,
    val steps: List<LessonStep> = LessonSteps,
    val step: LessonStep = LessonStep.SAY,
    val showCaptions: Boolean = true,
    val noorLine: NoorLine = NoorLine.Welcome(letter.name),
    val micStatus: MicStatus = MicStatus.PREPARING,
    val downloadPercent: Int = 0,
    /** Noor's listening model is downloaded and verified (the ONNX session may still be opening). */
    val isVoiceReady: Boolean = false,
    val micLevel: Float = 0f,
    val tries: Int = 0,
    val maxTries: Int = AppConfig.DEFAULT_MAX_TRIES,
    val lastScore: Int? = null,
    val bestPronunciation: Int? = null,
    val bestHandwriting: Int? = null,
    val isSayPassed: Boolean = false,
    val canContinueWithoutPass: Boolean = false,
    val canWrite: Boolean = false,
    val writingTries: Int = 0,
    val needsReview: Boolean = false,
    val unlockThreshold: Int = AppConfig.UNLOCK_THRESHOLD,
) : UiState {
    val stepNumber: Int get() = steps.indexOf(step) + 1
    val masteryPercent: Int get() = masteryOf(bestPronunciation, bestHandwriting)
    val masteryFraction: Float get() = masteryPercent / PERCENT
    val unlockFraction: Float get() = unlockThreshold / PERCENT
    val isMastered: Boolean get() = masteryPercent >= unlockThreshold

    /** On the Say step the learner may skip the letter (set aside for review) at any time. */
    val canSkip: Boolean get() = step == LessonStep.SAY && !canContinueWithoutPass && micStatus != MicStatus.RECORDING && micStatus != MicStatus.SCORING

    /** Mastered, or set aside with the 3-tries rule: the next letter is open either way. */
    val canGoNext: Boolean get() = isMastered || needsReview
    val resultAction: ResultAction
        get() = when {
            !canGoNext -> ResultAction.PRACTISE_AGAIN
            nextLetter == null -> ResultAction.FINISH_CHAPTER
            else -> ResultAction.NEXT_LETTER
        }

    /** While the model is missing or downloading, tapping the mic goes back to the voice setup. */
    val isMicEnabled: Boolean
        get() = micStatus == MicStatus.IDLE || micStatus == MicStatus.UNAVAILABLE || (micStatus == MicStatus.PREPARING && !isVoiceReady)
    val isListening: Boolean get() = micStatus == MicStatus.RECORDING

    val sayHint: SayHint
        get() = when (micStatus) {
            MicStatus.PREPARING -> SayHint.PREPARING
            MicStatus.UNAVAILABLE -> SayHint.UNAVAILABLE
            MicStatus.RECORDING -> SayHint.LISTENING
            MicStatus.SCORING -> SayHint.CHECKING
            MicStatus.IDLE -> idleHint
        }

    private val idleHint: SayHint
        get() = when {
            isSayPassed -> SayHint.PASSED
            lastScore != null -> SayHint.ATTEMPT
            else -> SayHint.TAP_AND_SAY
        }

    fun isDone(s: LessonStep): Boolean = steps.indexOf(s) < steps.indexOf(step)
}

private const val PERCENT = 100f

sealed interface LessonIntent : UiIntent {
    data object TapClose : LessonIntent
    data object ToggleCaptions : LessonIntent
    data object TapMic : LessonIntent
    data object TapWrite : LessonIntent
    data object ContinueAnyway : LessonIntent
    data object SkipLetter : LessonIntent
    data object CloseWriting : LessonIntent
    data object WritingDemoStarted : LessonIntent
    data class WritingChecked(val score: Int) : LessonIntent
    data object TapNext : LessonIntent
    data object PractiseAgain : LessonIntent

    /** The lesson is visible again (e.g. back from the Microphone Access screen). */
    data object ReturnToLesson : LessonIntent
}

sealed interface LessonEffect : UiEffect {
    data object Close : LessonEffect
    data class GoToNextLetter(val glyph: String?) : LessonEffect

    /** The listening model is gone (e.g. a broken file was discarded): the setup screen replaces the lesson. */
    data class OpenVoiceSetup(val glyph: String) : LessonEffect

    /** Saying needs the mic: show the Microphone Access screen, then come back to this lesson. */
    data class OpenMicAccess(val glyph: String) : LessonEffect

    /** A lesson moment the avatar reacts to (face, motion, talking). */
    data class CueTeacher(val event: TeacherEvent) : LessonEffect
}
