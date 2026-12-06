package com.alif.app.feature.lesson.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.common.AppConfig
import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.core.domain.model.Speech
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeacherEvent
import com.alif.app.core.domain.model.VoiceLine
import com.alif.app.core.domain.usecase.ObserveTeacherUseCase
import com.alif.app.core.domain.usecase.HasMicAccessUseCase
import com.alif.app.core.domain.usecase.SpeakUseCase
import com.alif.app.core.presentation.MviViewModel
import com.alif.app.feature.lesson.domain.EnsureModelUseCase
import com.alif.app.feature.lesson.domain.ObserveLetterProgressUseCase
import com.alif.app.feature.lesson.domain.ObserveModelStateUseCase
import com.alif.app.feature.lesson.domain.PrepareModelUseCase
import com.alif.app.feature.lesson.domain.RecordAndScoreUseCase
import com.alif.app.feature.lesson.domain.SaveLetterResultUseCase
import com.alif.app.ml.PronunciationEngine
import com.alif.app.ml.model.ModelState
import com.alif.app.ml.model.percent
import com.alif.app.ml.scoring.PronunciationResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Say → Write → Result for one letter. `glyph` comes from the type-safe route.
 * The teacher speaks her lines (schema §3.6 playlists) with captions; her face reacts (CueTeacher).
 * Tapping the mic cuts her off, so her voice is never recorded.
 */
class LessonViewModel(
    glyph: String,
    private val engine: PronunciationEngine,
    private val prepareModel: PrepareModelUseCase,
    private val recordAndScore: RecordAndScoreUseCase,
    private val saveResult: SaveLetterResultUseCase,
    private val observeProgress: ObserveLetterProgressUseCase,
    private val speak: SpeakUseCase,
    private val hasMicAccess: HasMicAccessUseCase,
    observeTeacher: ObserveTeacherUseCase,
    observeModel: ObserveModelStateUseCase,
    private val ensureModel: EnsureModelUseCase,
) : MviViewModel<LessonState, LessonIntent, LessonEffect>(initialState(glyph)) {

    private var speech: Job? = null

    /** The Microphone Access screen was opened for a Say attempt. */
    private var isWaitingForMic = false

    init {
        observeModel().onEach(::showModelState).launchIn(viewModelScope)
        observeTeacher().onEach(::showTeacher).launchIn(viewModelScope)
        viewModelScope.launch { restoreSavedScores() }
        cue(TeacherEvent.LESSON_START)
        say(Speech.Introduce(currentState.letter.glyph))
        startModelDownloadOnWifi()
    }

    override fun onIntent(intent: LessonIntent) = when (intent) {
        LessonIntent.TapClose -> sendEffect(LessonEffect.Close)
        LessonIntent.ToggleCaptions -> setState { copy(showCaptions = !showCaptions) }
        LessonIntent.TapMic -> tapMic()
        LessonIntent.TapWrite -> openWriting()
        LessonIntent.ContinueAnyway -> continueWithoutPass()
        LessonIntent.SkipLetter -> skipLetter()
        LessonIntent.CloseWriting -> setState { copy(step = LessonStep.SAY) }
        LessonIntent.WritingDemoStarted -> setState { copy(noorLine = NoorLine.WriteDemo) }
        is LessonIntent.WritingChecked -> onWritingChecked(intent.score)
        LessonIntent.TapNext -> goNext()
        LessonIntent.PractiseAgain -> practiseAgain()
        LessonIntent.ReturnToLesson -> returnToLesson()
    }

    // ---------------------------------------------------------------- listening setup

    private suspend fun restoreSavedScores() = showSaved(observeProgress(currentState.letter.glyph).first())

    private fun showSaved(saved: LetterProgress) = setState {
        copy(bestPronunciation = saved.pronunciationScore, bestHandwriting = saved.handwritingScore, needsReview = saved.needsReview)
    }

    /**
     * The voice setup runs before the lesson, so the model is normally there already; this check makes it
     * Ready here too. Should it be missing, the download starts on Wi-Fi while she talks.
     */
    private fun startModelDownloadOnWifi() {
        viewModelScope.launch { ensureModel() }
    }

    private fun showModelState(model: ModelState) = when (model) {
        is ModelState.Ready -> onModelReady()
        is ModelState.Downloading -> showModelPending(MicStatus.PREPARING, model.percent)
        ModelState.Verifying -> showModelPending(MicStatus.PREPARING, FULL_PERCENT)
        ModelState.NotInstalled, is ModelState.NeedsConfirmation, is ModelState.Failed -> showModelPending(MicStatus.UNAVAILABLE, currentState.downloadPercent)
    }

    /** Never interrupts a recording or scoring in progress. */
    private fun showModelPending(mic: MicStatus, percent: Int) = setState {
        if (micStatus == MicStatus.RECORDING || micStatus == MicStatus.SCORING) copy(isVoiceReady = false, downloadPercent = percent)
        else copy(isVoiceReady = false, micStatus = mic, downloadPercent = percent)
    }

    private fun onModelReady() {
        setState { copy(isVoiceReady = true) }
        prepareListening()
    }

    private fun prepareListening() {
        setState { copy(micStatus = MicStatus.PREPARING, noorLine = if (noorLine == NoorLine.CantListen) NoorLine.GettingReady else noorLine) }
        viewModelScope.launch { onPrepared(prepareModel()) }
    }

    private fun onPrepared(result: AppResult<Unit>) = when (result) {
        is AppResult.Success -> onListeningReady()
        is AppResult.Failure -> setState { copy(micStatus = MicStatus.UNAVAILABLE, noorLine = NoorLine.CantListen) }
    }

    private fun onListeningReady() =
        setState { copy(micStatus = MicStatus.IDLE, maxTries = engine.maxTries, noorLine = noorLine.afterReady(letter.name)) }

    /** Once listening works, a "can't listen / getting ready" caption goes back to the welcome. */
    private fun NoorLine.afterReady(letterName: String): NoorLine =
        if (this == NoorLine.CantListen || this == NoorLine.GettingReady) NoorLine.Welcome(letterName) else this

    // ---------------------------------------------------------------- say

    private fun tapMic() = when (currentState.micStatus) {
        MicStatus.IDLE -> listenIfAllowed()
        MicStatus.UNAVAILABLE -> if (currentState.isVoiceReady) prepareListening() else openVoiceSetup()
        MicStatus.PREPARING -> if (currentState.isVoiceReady) Unit else openVoiceSetup()
        MicStatus.RECORDING, MicStatus.SCORING -> Unit
    }

    /** Saying needs the model: the setup screen takes the lesson's place and reopens it once ready. */
    private fun openVoiceSetup() {
        stopSpeaking()
        sendEffect(LessonEffect.OpenVoiceSetup(currentState.letter.glyph))
    }

    /**
     * The mic is asked for only now: the model is Ready and the learner wants to speak. Without it, the
     * Microphone Access screen explains why (and handles Settings); coming back records straight away.
     */
    private fun listenIfAllowed() {
        if (hasMicAccess()) return recordAttempt()
        isWaitingForMic = true
        stopSpeaking()
        sendEffect(LessonEffect.OpenMicAccess(currentState.letter.glyph))
    }

    /** Back from the Microphone Access screen: allowed → record; skipped or denied → Noor asks for the mic. */
    private fun returnToLesson() {
        if (!isWaitingForMic) return
        isWaitingForMic = false
        if (hasMicAccess()) recordAttempt() else react(NoorLine.MicNeeded, TeacherEvent.NOTHING_HEARD)
    }

    private fun recordAttempt() {
        stopSpeaking()
        setState { copy(micStatus = MicStatus.RECORDING, noorLine = NoorLine.Listening) }
        cue(TeacherEvent.LEARNER_RECORDING)
        viewModelScope.launch { onRecorded(recordAndScore(currentState.letter.glyph, ::showMicLevel, ::showScoring)) }
    }

    private fun showMicLevel(level: Float) = setState { copy(micLevel = level) }

    private fun showScoring() {
        setState { copy(micStatus = MicStatus.SCORING, micLevel = 0f, noorLine = NoorLine.Checking) }
        cue(TeacherEvent.SCORING)
    }

    private fun onRecorded(result: AppResult<PronunciationResult>) {
        setState { copy(micStatus = MicStatus.IDLE, micLevel = 0f) }
        when (result) {
            is AppResult.Success -> onScored(result.data)
            is AppResult.Failure -> react(NoorLine.SomethingWrong, TeacherEvent.NOTHING_HEARD)
        }
    }

    private fun onScored(result: PronunciationResult) {
        // App rule: "nothing heard" doesn't count as a try; ask them to speak again.
        if (result.nothingHeard) return react(NoorLine.NothingHeard, TeacherEvent.NOTHING_HEARD, Speech.NothingHeard)
        val score = result.score.roundToInt()
        setState { withAttempt(score, result.passed) }
        react(feedbackFor(result), eventFor(result), speechFor(result))
    }

    private fun LessonState.withAttempt(score: Int, passed: Boolean): LessonState {
        val tries = tries + 1
        val sayPassed = isSayPassed || passed
        return copy(
            tries = tries,
            lastScore = score,
            bestPronunciation = maxOf(bestPronunciation ?: 0, score),
            isSayPassed = sayPassed,
            canWrite = canWrite || sayPassed,
            canContinueWithoutPass = !sayPassed && tries >= maxTries,
        )
    }

    private fun feedbackFor(result: PronunciationResult): NoorLine = when {
        result.passed && result.soundedLike == null -> NoorLine.Excellent
        result.passed -> NoorLine.Close(currentState.letter.glyph)
        else -> result.soundedLike?.let(Alphabet::byGlyph)?.let { NoorLine.SoundedLike(it.glyph, it.name) } ?: NoorLine.TryAgain
    }

    /** 90–100 exact letter → passed; 80–89 same sound family → accent; below → failed. */
    private fun eventFor(result: PronunciationResult): TeacherEvent = when {
        result.passed && result.soundedLike == null -> TeacherEvent.LETTER_PASSED
        result.passed -> TeacherEvent.LETTER_ACCENT
        else -> TeacherEvent.LETTER_FAILED
    }

    /** Last try = the 3-tries rule just offered "continue anyway", so she says "we'll practise it later". */
    private fun speechFor(result: PronunciationResult): Speech {
        val glyph = currentState.letter.glyph
        return when {
            result.passed && result.soundedLike == null -> Speech.Pass
            result.passed -> Speech.Close(glyph)
            else -> Speech.Fail(glyph, result.soundedLike, isLastTry = currentState.canContinueWithoutPass)
        }
    }

    /** 3-tries rule: Noor lets the learner move on and marks the letter for review. */
    private fun continueWithoutPass() {
        setState { copy(needsReview = true, canWrite = true, canContinueWithoutPass = false) }
        openWriting(NoorLine.PractiseLater)
    }

    /**
     * Skip (pass) without a passing score: the letter is saved for review, which opens the next one,
     * and the lesson moves on. A letter already mastered stays mastered.
     */
    private fun skipLetter() {
        if (!currentState.canSkip) return
        stopSpeaking()
        val s = currentState
        viewModelScope.launch {
            saveResult(s.letter.glyph, s.bestPronunciation, s.bestHandwriting, needsReview = !s.isMastered)
            sendEffect(LessonEffect.GoToNextLetter(s.nextLetter?.glyph))
        }
    }

    // ---------------------------------------------------------------- write

    private fun openWriting(line: NoorLine = NoorLine.WriteIntro) {
        if (!currentState.canWrite) return
        stopSpeaking()
        setState { copy(step = LessonStep.WRITE) }
        react(line, TeacherEvent.LEARNER_WRITING)
    }

    private fun onWritingChecked(score: Int) {
        val tries = currentState.writingTries + 1
        val passed = score >= AppConfig.SKILL_MINIMUM
        setState { copy(writingTries = tries, bestHandwriting = maxOf(bestHandwriting ?: 0, score)) }
        when {
            passed -> showResult(writingPassed = true)
            tries >= currentState.maxTries -> showResult(writingPassed = false)
            else -> react(NoorLine.WritingRetry, TeacherEvent.WRITING_RETRY)
        }
    }

    // ---------------------------------------------------------------- result

    private fun showResult(writingPassed: Boolean) {
        setState { copy(step = LessonStep.RESULT, needsReview = needsReview || !writingPassed) }
        val s = currentState
        when {
            s.isMastered -> react(NoorLine.Mastered(s.letter.name), TeacherEvent.LETTER_MASTERED)
            writingPassed -> react(NoorLine.WritingGood, TeacherEvent.WRITING_PASSED)
            else -> react(NoorLine.KeepPractising(s.letter.name), TeacherEvent.LESSON_RESULT)
        }
        viewModelScope.launch { saveResult(s.letter.glyph, s.bestPronunciation, s.bestHandwriting, s.needsReview && !s.isMastered) }
    }

    private fun goNext() {
        if (currentState.canGoNext) sendEffect(LessonEffect.GoToNextLetter(currentState.nextLetter?.glyph))
    }

    /** Same letter again from the Say step; best scores are kept. */
    private fun practiseAgain() {
        setState {
            copy(
                step = LessonStep.SAY, tries = 0, lastScore = null, isSayPassed = false, canWrite = false,
                canContinueWithoutPass = false, writingTries = 0, noorLine = NoorLine.Welcome(letter.name),
            )
        }
        cue(TeacherEvent.LESSON_START)
        say(Speech.Prompt(currentState.letter.glyph))
    }

    // ---------------------------------------------------------------- teacher

    private fun showTeacher(teacher: Teacher) = setState { copy(teacher = teacher) }

    /** [line] is the caption until her voice starts (and stays, if no lines are on the phone yet). */
    private fun react(line: NoorLine, event: TeacherEvent, speech: Speech? = null) {
        setState { copy(noorLine = line) }
        cue(event)
        speech?.let(::say)
    }

    /** One playlist at a time: a new one replaces whatever she was saying. */
    private fun say(speech: Speech) {
        stopSpeaking()
        this.speech = viewModelScope.launch { if (speak(speech, ::showSpokenLine)) cue(TeacherEvent.TEACHER_DONE) }
    }

    private fun showSpokenLine(line: VoiceLine) {
        setState { copy(noorLine = NoorLine.Spoken(line.caption)) }
        cue(TeacherEvent.TEACHER_SPEAKING)
    }

    private fun stopSpeaking() {
        speech?.cancel()
    }

    private fun cue(event: TeacherEvent) = sendEffect(LessonEffect.CueTeacher(event))

    private companion object {
        const val FULL_PERCENT = 100

        fun initialState(glyph: String): LessonState {
            val letter = Alphabet.byGlyph(glyph) ?: Alphabet.letters.first()
            return LessonState(letter = letter, nextLetter = Alphabet.next(letter.glyph), noorLine = NoorLine.Welcome(letter.name))
        }
    }
}
