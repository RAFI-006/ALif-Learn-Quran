package com.alif.app.feature.lesson.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.common.Clock
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeacherEvent
import com.alif.app.core.domain.usecase.ObserveTeacherUseCase
import com.alif.app.core.presentation.MviViewModel
import com.alif.app.feature.lesson.domain.CancelModelDownloadUseCase
import com.alif.app.feature.lesson.domain.EnsureModelUseCase
import com.alif.app.feature.lesson.domain.ObserveModelStateUseCase
import com.alif.app.feature.lesson.domain.ObserveVoiceCollectionUseCase
import com.alif.app.feature.lesson.domain.RetryModelDownloadUseCase
import com.alif.app.feature.lesson.domain.minutesLeft
import com.alif.app.ml.model.ModelFailure
import com.alif.app.ml.model.ModelState
import com.alif.app.ml.model.percent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * The Offline Voice Setup screen before a lesson: progress in MB with time left, pause/resume, the
 * mobile-data question and the error states with Retry. Once the model is ready the avatar greets the
 * learner and the lesson opens.
 */
class VoiceSetupViewModel(
    glyph: String,
    observeModel: ObserveModelStateUseCase,
    observeTeacher: ObserveTeacherUseCase,
    observeVoiceCollection: ObserveVoiceCollectionUseCase,
    private val ensureModel: EnsureModelUseCase,
    private val retryDownload: RetryModelDownloadUseCase,
    private val cancelDownload: CancelModelDownloadUseCase,
    private val clock: Clock,
) : MviViewModel<VoiceSetupState, VoiceSetupIntent, VoiceSetupEffect>(
    VoiceSetupState(glyph = glyph, canLeaveApp = observeModel.downloadsInBackground),
) {
    /** Where the current speed sample started: (time, bytes). Reset on every pause or failure. */
    private var speedStart: Pair<Long, Long>? = null

    /** The short "ready" moment before the lesson opens; started once. */
    private var opening: Job? = null

    init {
        observeModel().onEach(::show).launchIn(viewModelScope)
        observeTeacher().onEach(::showTeacher).launchIn(viewModelScope)
        observeVoiceCollection().onEach(::showVoiceCollection).launchIn(viewModelScope)
        startDownload()
    }

    override fun onIntent(intent: VoiceSetupIntent) = when (intent) {
        VoiceSetupIntent.Close, VoiceSetupIntent.WaitForWifi -> close()
        VoiceSetupIntent.Pause -> cancelDownload()
        VoiceSetupIntent.Resume, VoiceSetupIntent.Retry -> retry()
        VoiceSetupIntent.UseMobileData -> confirmMobileData()
    }

    /** Re-runs the checks (offline, space, mobile data); a download already running just carries on. */
    private fun startDownload() {
        viewModelScope.launch { ensureModel() }
    }

    private fun close() {
        opening?.cancel()
        sendEffect(VoiceSetupEffect.Closed)
    }

    private fun retry() {
        viewModelScope.launch { retryDownload() }
    }

    private fun confirmMobileData() {
        viewModelScope.launch { ensureModel(userConfirmedCellular = true) }
    }

    private fun showTeacher(teacher: Teacher) = setState { copy(teacher = teacher) }

    private fun showVoiceCollection(isOn: Boolean) = setState { copy(isVoiceCollectionOn = isOn) }

    private fun show(model: ModelState) = when (model) {
        ModelState.NotInstalled -> setState { copy(phase = VoiceSetupPhase.PREPARING, problem = null) }
        is ModelState.NeedsConfirmation -> setState { copy(phase = VoiceSetupPhase.CONFIRM_MOBILE_DATA, problem = null, totalMb = model.sizeBytes.toWholeMb()) }
        is ModelState.Downloading -> showProgress(model)
        ModelState.Verifying -> setState { copy(phase = VoiceSetupPhase.VERIFYING, problem = null, percent = FULL, minutesLeft = null) }
        is ModelState.Ready -> showReady()
        is ModelState.Failed -> showStopped(model.reason)
    }

    private fun showProgress(model: ModelState.Downloading) {
        val now = clock.now()
        val (startAt, startBytes) = speedStart ?: (now to model.bytesDone).also { speedStart = it }
        setState {
            copy(
                phase = VoiceSetupPhase.DOWNLOADING, problem = null,
                percent = model.percent, stage = stageFor(model.percent),
                doneMb = model.bytesDone.toWholeMb(), totalMb = model.bytesTotal.toWholeMb(),
                minutesLeft = minutesLeft(startAt, startBytes, now, model.bytesDone, model.bytesTotal),
            )
        }
    }

    /** The finished avatar greets the learner for a moment, then the lesson opens. */
    private fun showReady() {
        if (opening != null) return
        setState { copy(phase = VoiceSetupPhase.READY, problem = null, percent = FULL, stage = SetupStage.BUILDING, minutesLeft = null) }
        sendEffect(VoiceSetupEffect.CueTeacher(TeacherEvent.LESSON_START))
        opening = viewModelScope.launch { openLessonAfterGreeting() }
    }

    private suspend fun openLessonAfterGreeting() {
        delay(READY_GREETING_MS)
        sendEffect(VoiceSetupEffect.OpenLesson(currentState.glyph))
    }

    /** Cancel = paused (progress stays on screen); anything else is an error with Retry. */
    private fun showStopped(reason: ModelFailure) {
        speedStart = null
        when (reason) {
            ModelFailure.CANCELLED -> setState { copy(phase = VoiceSetupPhase.PAUSED, problem = null, minutesLeft = null) }
            else -> setState { copy(phase = VoiceSetupPhase.FAILED, problem = reason.toProblem(), minutesLeft = null) }
        }
    }

    private fun stageFor(percent: Int): SetupStage = when {
        percent < GATHERING_FROM -> SetupStage.DOWNLOADING
        percent < BUILDING_FROM -> SetupStage.GATHERING
        else -> SetupStage.BUILDING
    }

    private fun ModelFailure.toProblem(): VoiceSetupProblem = when (this) {
        ModelFailure.OFFLINE -> VoiceSetupProblem.OFFLINE
        ModelFailure.STORAGE -> VoiceSetupProblem.STORAGE
        ModelFailure.CHECKSUM -> VoiceSetupProblem.CHECKSUM
        ModelFailure.NETWORK -> VoiceSetupProblem.NETWORK
        ModelFailure.NOT_HOSTED -> VoiceSetupProblem.NOT_HOSTED
        ModelFailure.BROKEN_FILE -> VoiceSetupProblem.BROKEN_FILE
        ModelFailure.CANCELLED, ModelFailure.UNKNOWN -> VoiceSetupProblem.UNKNOWN
    }

    private fun Long.toWholeMb(): Int = (this / BYTES_PER_MB).toInt()

    companion object {
        /** How long the finished avatar is shown before the lesson opens. */
        const val READY_GREETING_MS = 1_200L

        private const val FULL = 100
        private const val BYTES_PER_MB = 1_000_000L
        private const val GATHERING_FROM = 34
        private const val BUILDING_FROM = 67
    }
}
