package com.alif.app.feature.micaccess.presentation

import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState

/** What happened the last time the system was asked. */
enum class MicAskResult { NOT_ASKED, DENIED, BLOCKED }

/** At the first Say attempt (model ready): why Noor needs the mic, then the system dialog (or Settings once it's blocked). */
data class MicAccessState(
    val glyph: String,
    val askResult: MicAskResult = MicAskResult.NOT_ASKED,
    val isAsking: Boolean = false,
) : UiState {
    /** The system won't show its dialog again: the main button opens Settings instead. */
    val isBlocked: Boolean get() = askResult == MicAskResult.BLOCKED
    val isDenied: Boolean get() = askResult == MicAskResult.DENIED
}

sealed interface MicAccessIntent : UiIntent {
    data object TapAllow : MicAccessIntent
    data object TapSkip : MicAccessIntent
    data object TapBack : MicAccessIntent

    /** The screen is visible again (e.g. back from Settings): the mic may be on now. */
    data object ReturnToScreen : MicAccessIntent
}

sealed interface MicAccessEffect : UiEffect {
    data object GoBack : MicAccessEffect

    /** Allowed or skipped: back to the lesson, which records (or has Noor ask again). */
    data object BackToLesson : MicAccessEffect
}
