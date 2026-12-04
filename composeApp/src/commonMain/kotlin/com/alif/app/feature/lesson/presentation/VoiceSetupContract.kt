package com.alif.app.feature.lesson.presentation

import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeacherEvent
import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState

/** Which version of the Offline Voice Setup screen to show. */
enum class VoiceSetupPhase { PREPARING, DOWNLOADING, PAUSED, VERIFYING, READY, CONFIRM_MOBILE_DATA, FAILED }

/** Why the download stopped (only in [VoiceSetupPhase.FAILED]). */
enum class VoiceSetupProblem { OFFLINE, STORAGE, CHECKSUM, NETWORK, NOT_HOSTED, BROKEN_FILE, UNKNOWN }

/** The headline while downloading moves through these as the percentage grows. */
enum class SetupStage { DOWNLOADING, GATHERING, BUILDING }

/**
 * Stitch: ALIF - Offline Voice Setup. The one-time download of the teacher's listening model, shown
 * before the lesson opens; once it is ready the lesson replaces this screen.
 */
data class VoiceSetupState(
    val glyph: String,
    val teacher: Teacher = Teacher.Default,
    val phase: VoiceSetupPhase = VoiceSetupPhase.PREPARING,
    val stage: SetupStage = SetupStage.DOWNLOADING,
    val problem: VoiceSetupProblem? = null,
    val percent: Int = 0,
    val doneMb: Int = 0,
    val totalMb: Int = 0,
    /** `null` = not known yet, `0` = less than a minute. */
    val minutesLeft: Int? = null,
    val canLeaveApp: Boolean = false,
    /** The beta `uploadVoiceRecordings` flag is on. */
    val isVoiceCollectionOn: Boolean = false,
) : UiState {
    val progress: Float get() = percent / PERCENT
    val isOffline: Boolean get() = problem == VoiceSetupProblem.OFFLINE
    val isInProgress: Boolean get() = phase == VoiceSetupPhase.PREPARING || phase == VoiceSetupPhase.DOWNLOADING || phase == VoiceSetupPhase.VERIFYING
    val showsTips: Boolean get() = isInProgress || phase == VoiceSetupPhase.PAUSED
    val showsPrivacyCard: Boolean get() = showsTips && isVoiceCollectionOn
    val canPause: Boolean get() = phase == VoiceSetupPhase.DOWNLOADING
    val canResume: Boolean get() = phase == VoiceSetupPhase.PAUSED
    val canRetry: Boolean get() = phase == VoiceSetupPhase.FAILED
}

private const val PERCENT = 100f

sealed interface VoiceSetupIntent : UiIntent {
    data object Close : VoiceSetupIntent
    data object Pause : VoiceSetupIntent
    data object Resume : VoiceSetupIntent
    data object Retry : VoiceSetupIntent
    data object UseMobileData : VoiceSetupIntent
    data object WaitForWifi : VoiceSetupIntent
}

sealed interface VoiceSetupEffect : UiEffect {
    /** Back to where the lesson was opened from; the download carries on if it can. */
    data object Closed : VoiceSetupEffect

    /** Everything is on the phone: the lesson takes this screen's place. */
    data class OpenLesson(val glyph: String) : VoiceSetupEffect

    /** A moment the avatar reacts to (her greeting once she is ready). */
    data class CueTeacher(val event: TeacherEvent) : VoiceSetupEffect
}
