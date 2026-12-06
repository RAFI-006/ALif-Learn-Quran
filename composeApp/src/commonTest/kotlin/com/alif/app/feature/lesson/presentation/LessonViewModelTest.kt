package com.alif.app.feature.lesson.presentation

import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeacherEvent
import com.alif.app.feature.lesson.domain.ObserveLetterProgressUseCase
import com.alif.app.feature.lesson.domain.PrepareModelUseCase
import com.alif.app.feature.lesson.domain.RecordAndScoreUseCase
import com.alif.app.feature.lesson.domain.SaveLetterResultUseCase
import com.alif.app.feature.lesson.domain.SaveRecordingUseCase
import com.alif.app.core.common.AppScope
import com.alif.app.testing.FakeRecordingRepository
import com.alif.app.testing.TestDispatchers
import com.alif.app.testing.recordingConfig
import com.alif.app.core.audio.Earcon
import com.alif.app.core.domain.usecase.ObserveTeacherUseCase
import com.alif.app.core.domain.usecase.HasMicAccessUseCase
import com.alif.app.core.domain.usecase.SpeakUseCase
import com.alif.app.feature.lesson.domain.EnsureModelUseCase
import com.alif.app.feature.lesson.domain.ObserveModelStateUseCase
import com.alif.app.ml.PronunciationEngine
import com.alif.app.ml.model.ModelSessionProvider
import com.alif.app.ml.model.ModelState
import com.alif.app.testing.FakeAudioPlayer
import com.alif.app.testing.FakeAudioRecorder
import com.alif.app.testing.FakeEarconPlayer
import com.alif.app.testing.FakeMicPermission
import com.alif.app.testing.FakeModelRepository
import com.alif.app.testing.FakePhonemeModel
import com.alif.app.testing.FakeProfileRepository
import com.alif.app.testing.FakeProgressRepository
import com.alif.app.testing.FakeVoiceLineRepository
import com.alif.app.testing.TestScoring
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Lesson for ب with the real engine + scorer on fake audio and a fake model. */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonViewModelTest {
    private val model = FakePhonemeModel()
    private val recorder = FakeAudioRecorder()
    private val progress = FakeProgressRepository()

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private val models = FakeModelRepository()

    private val player = FakeAudioPlayer()

    private val earcons = FakeEarconPlayer()

    private val mic = FakeMicPermission()

    private val recordings = FakeRecordingRepository()

    /** No teacher lines on the phone by default, so captions stay the app strings. */
    private fun viewModel(
        voices: FakeVoiceLineRepository = FakeVoiceLineRepository(),
        profiles: FakeProfileRepository = FakeProfileRepository(),
        uploadVoiceRecordings: Boolean = false,
    ): LessonViewModel {
        val saveRecording = SaveRecordingUseCase(recordingConfig(uploadVoiceRecordings), recordings, AppScope(TestDispatchers(UnconfinedTestDispatcher())))
        val engine = PronunciationEngine(models, ModelSessionProvider(model))
        return LessonViewModel(
            glyph = BAA,
            engine = engine,
            prepareModel = PrepareModelUseCase(engine),
            recordAndScore = RecordAndScoreUseCase(recorder, engine, progress, earcons, saveRecording),
            saveResult = SaveLetterResultUseCase(progress),
            observeProgress = ObserveLetterProgressUseCase(progress),
            speak = SpeakUseCase(voices, player, profiles, Random(1)),
            hasMicAccess = HasMicAccessUseCase(mic),
            observeTeacher = ObserveTeacherUseCase(profiles),
            observeModel = ObserveModelStateUseCase(models),
            ensureModel = EnsureModelUseCase(models),
        )
    }

    /** Collects the teacher cues the screen would forward to the avatar. */
    private fun TestScope.cuesOf(vm: LessonViewModel): List<TeacherEvent> {
        val cues = mutableListOf<TeacherEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.collect { (it as? LessonEffect.CueTeacher)?.let { c -> cues += c.event } } }
        return cues
    }

    private fun LessonViewModel.say(vararg tokens: String) {
        model.output = TestScoring.clip(*tokens)
        onIntent(LessonIntent.TapMic)
    }

    @Test fun boysLearnWithKhurram() = runTest {
        val profiles = FakeProfileRepository()
        profiles.saveAddressAs(AddressAs.MALE)
        assertEquals(Teacher.KHURRAM, viewModel(profiles = profiles).state.value.teacher)
    }

    @Test fun girlsLearnWithNoor() = runTest {
        val profiles = FakeProfileRepository()
        profiles.saveAddressAs(AddressAs.FEMALE)
        assertEquals(Teacher.NOOR, viewModel(profiles = profiles).state.value.teacher)
    }

    @Test fun lessonStartsAtSayWithTheMicReady() = runTest {
        val vm = viewModel()
        val cues = cuesOf(vm)
        val state = vm.state.value
        assertEquals(LessonStep.SAY, state.step)
        assertEquals(MicStatus.IDLE, state.micStatus)
        assertEquals(3, state.maxTries)
        assertEquals(SayHint.TAP_AND_SAY, state.sayHint)
        assertEquals(TeacherEvent.LESSON_START, cues.first())
    }

    @Test fun openingTheLessonStartsTheDownloadWithoutAskingAboutMobileData() = runTest {
        models.state.value = ModelState.NotInstalled
        viewModel()
        assertEquals(listOf(false), models.ensureCalls)
    }

    @Test fun micWithoutTheModelGoesBackToTheVoiceSetupInsteadOfRecording() = runTest {
        models.state.value = ModelState.NotInstalled
        models.offline = true
        val vm = viewModel()
        val effects = effectsOf(vm)
        assertEquals(MicStatus.UNAVAILABLE, vm.state.value.micStatus)

        vm.onIntent(LessonIntent.TapMic)
        assertEquals(listOf<LessonEffect>(LessonEffect.OpenVoiceSetup(BAA)), effects)
        assertEquals(0, progress.attempts.size)
    }

    @Test fun micWhileDownloadingStaysTappableAndOpensTheVoiceSetup() = runTest {
        models.state.value = ModelState.NotInstalled
        models.holdDownload = true
        val vm = viewModel()
        models.state.value = ModelState.Downloading(149_500_000L, FakeModelRepository.TOTAL_BYTES)
        assertEquals(MicStatus.PREPARING, vm.state.value.micStatus)
        assertEquals(50, vm.state.value.downloadPercent)
        assertTrue(vm.state.value.isMicEnabled)

        val effects = effectsOf(vm)
        vm.onIntent(LessonIntent.TapMic)
        assertEquals(listOf<LessonEffect>(LessonEffect.OpenVoiceSetup(BAA)), effects)
    }

    @Test fun brokenModelFileIsDiscardedAndTheMicGoesBackToTheVoiceSetup() = runTest {
        model.broken = true
        val vm = viewModel()
        val effects = effectsOf(vm)
        assertEquals(NoorLine.CantListen, vm.state.value.noorLine)
        assertEquals(ModelState.NotInstalled, models.state.value)

        vm.onIntent(LessonIntent.TapMic)
        assertEquals(listOf<LessonEffect>(LessonEffect.OpenVoiceSetup(BAA)), effects)
    }

    @Test fun nothingHeardIsNotATry() = runTest {
        val vm = viewModel()
        recorder.silent = true
        vm.onIntent(LessonIntent.TapMic)
        assertEquals(0, vm.state.value.tries)
        assertEquals(NoorLine.NothingHeard, vm.state.value.noorLine)

        recorder.silent = false
        vm.say("aa")
        assertEquals(0, vm.state.value.tries)
    }

    @Test fun betaKeepsTheScoredRecordingLinkedToItsAttempt() = runTest {
        val vm = viewModel(uploadVoiceRecordings = true)
        vm.say("b", "aa")
        val saved = recordings.saved.single()
        val attempt = progress.attempts.single()
        assertEquals(attempt.attemptId, saved.attemptId)
        assertEquals(BAA, saved.glyph)
        assertEquals(attempt.result, saved.result)
        assertTrue(saved.samples.isNotEmpty())
    }

    @Test fun withoutTheBetaFlagNoRecordingIsKept() = runTest {
        val vm = viewModel()
        vm.say("b", "aa")
        recorder.silent = true
        vm.onIntent(LessonIntent.TapMic)
        assertEquals(1, progress.attempts.size)
        assertTrue(recordings.saved.isEmpty())
    }

    @Test fun exactLetterPassesAndOpensWriting() = runTest {
        val vm = viewModel()
        val cues = cuesOf(vm)
        vm.say("b", "aa")
        val state = vm.state.value
        assertEquals(1, state.tries)
        assertTrue(state.isSayPassed && state.canWrite)
        assertTrue((state.lastScore ?: 0) >= 90)
        assertEquals(NoorLine.Excellent, state.noorLine)
        assertEquals(SayHint.PASSED, state.sayHint)
        assertEquals(0f, state.micLevel)
        assertTrue(TeacherEvent.LEARNER_RECORDING in cues && TeacherEvent.SCORING in cues)
        assertEquals(TeacherEvent.LETTER_PASSED, cues.last())
        assertEquals(1, progress.attempts.size)
    }

    @Test fun sameFamilyPassesWithAnAccentNod() = runTest {
        val vm = viewModel()
        val cues = cuesOf(vm)
        vm.say("m", "aa")
        assertTrue(vm.state.value.isSayPassed)
        assertEquals(NoorLine.Close(BAA), vm.state.value.noorLine)
        assertEquals(TeacherEvent.LETTER_ACCENT, cues.last())
    }

    @Test fun threeMissesOfferToContinueAndMarkForReview() = runTest {
        val vm = viewModel()
        repeat(3) { vm.say("q", "aa") }
        val missed = vm.state.value
        assertEquals(NoorLine.SoundedLike("ق", "Qaaf"), missed.noorLine)
        assertFalse(missed.canWrite)
        assertTrue(missed.canContinueWithoutPass)

        vm.onIntent(LessonIntent.ContinueAnyway)
        assertEquals(LessonStep.WRITE, vm.state.value.step)
        assertTrue(vm.state.value.needsReview)
        assertEquals(NoorLine.PractiseLater, vm.state.value.noorLine)
    }

    @Test fun skippingWithoutPassingMarksForReviewAndGoesToTheNextLetter() = runTest {
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.say("q", "aa")
        assertTrue(vm.state.value.canSkip)

        vm.onIntent(LessonIntent.SkipLetter)
        assertEquals(listOf<LessonEffect>(LessonEffect.GoToNextLetter("ت")), effects)
        val saved = progress.progress.value[BAA]
        assertEquals(true, saved?.needsReview)
        assertEquals(false, saved?.mastered)
    }

    @Test fun skipGivesWayToContinueLaterAfterThreeMisses() = runTest {
        val vm = viewModel()
        repeat(3) { vm.say("q", "aa") }
        assertFalse(vm.state.value.canSkip)
    }

    @Test fun writeStaysLockedUntilSayPasses() = runTest {
        val vm = viewModel()
        vm.onIntent(LessonIntent.TapWrite)
        assertEquals(LessonStep.SAY, vm.state.value.step)
    }

    @Test fun goodWritingAfterAGoodSayMastersTheLetter() = runTest {
        val vm = viewModel()
        vm.say("b", "aa")
        vm.onIntent(LessonIntent.TapWrite)
        vm.onIntent(LessonIntent.WritingChecked(88))
        val state = vm.state.value
        assertEquals(LessonStep.RESULT, state.step)
        assertTrue(state.isMastered)
        assertEquals(ResultAction.NEXT_LETTER, state.resultAction)
        assertEquals(true, progress.progress.value[BAA]?.mastered)
    }

    @Test fun weakWritingGetsRetriesThenMovesOnForReview() = runTest {
        val vm = viewModel()
        vm.say("b", "aa")
        vm.onIntent(LessonIntent.TapWrite)
        repeat(2) { vm.onIntent(LessonIntent.WritingChecked(30)) }
        assertEquals(LessonStep.WRITE, vm.state.value.step)
        assertEquals(NoorLine.WritingRetry, vm.state.value.noorLine)

        vm.onIntent(LessonIntent.WritingChecked(40))
        val state = vm.state.value
        assertEquals(LessonStep.RESULT, state.step)
        assertFalse(state.isMastered)
        assertTrue(state.canGoNext)
        assertEquals(true, progress.progress.value[BAA]?.needsReview)
    }

    @Test fun practiseAgainKeepsBestScoresAndStartsOver() = runTest {
        val vm = viewModel()
        vm.say("b", "aa")
        val best = vm.state.value.bestPronunciation
        vm.onIntent(LessonIntent.PractiseAgain)
        val state = vm.state.value
        assertEquals(LessonStep.SAY, state.step)
        assertEquals(0, state.tries)
        assertNull(state.lastScore)
        assertEquals(best, state.bestPronunciation)
    }

    @Test fun teacherIntroducesTheLetterAndCaptionsFollowHerVoice() = runTest {
        val vm = viewModel(FakeVoiceLineRepository(LINES))
        assertEquals(listOf("/voice/intro_baa.mp3", "/voice/say_baa.mp3"), player.played.map { it.first })
        assertEquals(NoorLine.Spoken("Now you say it: Baa."), vm.state.value.noorLine)
    }

    @Test fun passSpeaksAPassLineThenSheIsDone() = runTest {
        val vm = viewModel(FakeVoiceLineRepository(LINES))
        val cues = cuesOf(vm)
        vm.say("b", "aa")
        assertEquals(NoorLine.Spoken("Beautiful."), vm.state.value.noorLine)
        assertEquals(listOf(TeacherEvent.LETTER_PASSED, TeacherEvent.TEACHER_SPEAKING, TeacherEvent.TEACHER_DONE), cues.takeLast(3))
    }

    @Test fun thirdMissSaysWhatItSoundedLikeThenMovesOn() = runTest {
        val vm = viewModel(FakeVoiceLineRepository(LINES))
        repeat(2) { vm.say("q", "aa") }
        assertEquals("/voice/fail_try_1.mp3", player.played.last().first)
        vm.say("q", "aa")
        assertEquals(listOf("/voice/like_qaaf.mp3", "/voice/move_on_1.mp3"), player.played.takeLast(2).map { it.first })
    }

    @Test fun tappingTheMicCutsTheTeacherOff() = runTest {
        player.hangs = true
        val vm = viewModel(FakeVoiceLineRepository(LINES))
        assertFalse(player.wasCancelled)
        vm.onIntent(LessonIntent.TapMic)
        assertTrue(player.wasCancelled)
        assertEquals(MicStatus.IDLE, vm.state.value.micStatus)
    }

    @Test fun micChimesBeforeAndAfterListening() = runTest {
        val vm = viewModel()
        vm.say("b", "aa")
        assertEquals(listOf(Earcon.LISTEN_START, Earcon.LISTEN_END), earcons.played)

        recorder.silent = true
        vm.onIntent(LessonIntent.TapMic)
        assertEquals(listOf(Earcon.LISTEN_START, Earcon.LISTEN_END), earcons.played.takeLast(2))
    }

    /** The effects the screen would act on, other than the avatar cues. */
    private fun TestScope.effectsOf(vm: LessonViewModel): List<LessonEffect> {
        val effects = mutableListOf<LessonEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.collect { if (it !is LessonEffect.CueTeacher) effects += it } }
        return effects
    }

    @Test fun withoutTheMicTheMicAccessScreenOpensAndAllowingRecordsOnReturn() = runTest {
        mic.granted = false
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.say("b", "aa")
        assertEquals(listOf<LessonEffect>(LessonEffect.OpenMicAccess(BAA)), effects)
        assertEquals(0, vm.state.value.tries)

        mic.granted = true
        vm.onIntent(LessonIntent.ReturnToLesson)
        assertEquals(1, vm.state.value.tries)
    }

    @Test fun skippingTheMicAccessScreenIsExplainedAndNothingIsRecorded() = runTest {
        mic.granted = false
        val vm = viewModel()
        vm.say("b", "aa")
        vm.onIntent(LessonIntent.ReturnToLesson)
        assertEquals(NoorLine.MicNeeded, vm.state.value.noorLine)
        assertEquals(0, vm.state.value.tries)
        assertTrue(earcons.played.isEmpty())
    }

    @Test fun theMicIsAskedForOnlyAfterTheModelIsDownloaded() = runTest {
        mic.granted = false
        models.state.value = ModelState.NotInstalled
        models.holdDownload = true
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.onIntent(LessonIntent.TapMic)
        assertEquals(listOf<LessonEffect>(LessonEffect.OpenVoiceSetup(BAA)), effects)

        models.state.value = FakeModelRepository.READY
        vm.onIntent(LessonIntent.TapMic)
        assertEquals(listOf(LessonEffect.OpenVoiceSetup(BAA), LessonEffect.OpenMicAccess(BAA)), effects)
    }

    @Test fun returningWithoutHavingAskedDoesNothing() = runTest {
        val vm = viewModel()
        vm.onIntent(LessonIntent.ReturnToLesson)
        assertEquals(0, vm.state.value.tries)
        assertEquals(MicStatus.IDLE, vm.state.value.micStatus)
    }

    private companion object {
        const val BAA = "ب"
        val LINES = mapOf(
            "intro_baa" to "[warmly] This is Baa.", "say_baa" to "[warmly] Now you say it: Baa.",
            "pass_1" to "[warmly] Beautiful.", "like_qaaf" to "[thoughtfully] Hmm, that sounded like Qaaf.",
            "tip_baa" to "[calmly] Press your lips together.", "fail_try_1" to "[encouragingly] Try once more.",
            "move_on_1" to "[reassuringly] We'll practise this one again later.",
        )
    }
}
