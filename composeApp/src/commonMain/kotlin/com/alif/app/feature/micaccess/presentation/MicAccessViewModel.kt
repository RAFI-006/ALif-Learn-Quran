package com.alif.app.feature.micaccess.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.domain.usecase.HasMicAccessUseCase
import com.alif.app.core.domain.usecase.OpenMicSettingsUseCase
import com.alif.app.core.domain.usecase.RequestMicAccessUseCase
import com.alif.app.core.platform.MicAccess
import com.alif.app.core.presentation.MviViewModel
import kotlinx.coroutines.launch

/**
 * Microphone Access (Stitch: ALIF - Microphone Access), opened by the lesson when the learner wants to Say
 * a letter (after Noor's listening model is downloaded) and the mic isn't allowed yet.
 * Allow → system dialog → back to the lesson. Skip → back to the lesson without the mic.
 */
class MicAccessViewModel(
    glyph: String,
    private val hasMicAccess: HasMicAccessUseCase,
    private val requestMicAccess: RequestMicAccessUseCase,
    private val openMicSettings: OpenMicSettingsUseCase,
) : MviViewModel<MicAccessState, MicAccessIntent, MicAccessEffect>(MicAccessState(glyph)) {

    /** Leaves once; a resume and a dialog answer can both arrive while leaving. */
    private var hasLeft = false

    override fun onIntent(intent: MicAccessIntent) = when (intent) {
        MicAccessIntent.TapAllow -> allowMic()
        MicAccessIntent.TapSkip -> backToLesson()
        MicAccessIntent.TapBack -> sendEffect(MicAccessEffect.GoBack)
        MicAccessIntent.ReturnToScreen -> openLessonIfAllowed()
    }

    private fun allowMic() = when {
        currentState.isAsking -> Unit
        currentState.isBlocked -> openMicSettings()
        else -> askSystem()
    }

    private fun askSystem() {
        setState { copy(isAsking = true) }
        viewModelScope.launch { onAnswer(requestMicAccess()) }
    }

    private fun onAnswer(access: MicAccess) {
        setState { copy(isAsking = false) }
        when (access) {
            MicAccess.GRANTED -> backToLesson()
            MicAccess.DENIED -> setState { copy(askResult = MicAskResult.DENIED) }
            MicAccess.BLOCKED -> setState { copy(askResult = MicAskResult.BLOCKED) }
        }
    }

    private fun openLessonIfAllowed() {
        if (hasMicAccess()) backToLesson()
    }

    private fun backToLesson() {
        if (hasLeft) return
        hasLeft = true
        sendEffect(MicAccessEffect.BackToLesson)
    }
}
