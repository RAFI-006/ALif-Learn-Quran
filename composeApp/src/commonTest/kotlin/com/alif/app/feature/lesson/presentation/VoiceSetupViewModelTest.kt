package com.alif.app.feature.lesson.presentation

import com.alif.app.core.common.Clock
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeacherEvent
import com.alif.app.core.domain.usecase.ObserveTeacherUseCase
import com.alif.app.feature.lesson.domain.CancelModelDownloadUseCase
import com.alif.app.feature.lesson.domain.EnsureModelUseCase
import com.alif.app.feature.lesson.domain.ObserveModelStateUseCase
import com.alif.app.feature.lesson.domain.ObserveVoiceCollectionUseCase
import com.alif.app.feature.lesson.domain.RetryModelDownloadUseCase
import com.alif.app.ml.model.ModelFailure
import com.alif.app.ml.model.ModelState
import com.alif.app.testing.FakeModelRepository
import com.alif.app.testing.FakeProfileRepository
import com.alif.app.testing.recordingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class VoiceSetupViewModelTest {
    private val models = FakeModelRepository(ready = false, holdDownload = true)
    private val profiles = FakeProfileRepository()
    private var now = 0L

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(uploadVoiceRecordings: Boolean = false) = VoiceSetupViewModel(
        glyph = "ا",
        observeModel = ObserveModelStateUseCase(models),
        observeTeacher = ObserveTeacherUseCase(profiles),
        observeVoiceCollection = ObserveVoiceCollectionUseCase(recordingConfig(uploadVoiceRecordings)),
        ensureModel = EnsureModelUseCase(models),
        retryDownload = RetryModelDownloadUseCase(models),
        cancelDownload = CancelModelDownloadUseCase(models),
        clock = Clock { now },
    )

    private fun TestScope.effectsOf(vm: VoiceSetupViewModel): List<VoiceSetupEffect> {
        val effects = mutableListOf<VoiceSetupEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.collect { effects += it } }
        return effects
    }

    @Test fun openingTheScreenRunsTheChecksAndStartsTheDownload() = runTest {
        val vm = viewModel()
        assertEquals(listOf(false), models.ensureCalls)
        assertEquals(VoiceSetupPhase.DOWNLOADING, vm.state.value.phase)
    }

    @Test fun downloadShowsMegabytesPercentAndTimeLeft() = runTest {
        val vm = viewModel()
        now = 60_000
        models.state.value = ModelState.Downloading(128_000_000, 299_000_000)

        val state = vm.state.value
        assertEquals(VoiceSetupPhase.DOWNLOADING, state.phase)
        assertEquals(128, state.doneMb)
        assertEquals(299, state.totalMb)
        assertEquals(42, state.percent)
        assertEquals(2, state.minutesLeft)
        assertTrue(state.canPause && state.showsTips && state.canLeaveApp)
    }

    @Test fun headlineMovesFromDownloadingToGatheringToBuilding() = runTest {
        val vm = viewModel()
        models.state.value = ModelState.Downloading(30_000_000, 100_000_000)
        assertEquals(SetupStage.DOWNLOADING, vm.state.value.stage)
        models.state.value = ModelState.Downloading(50_000_000, 100_000_000)
        assertEquals(SetupStage.GATHERING, vm.state.value.stage)
        models.state.value = ModelState.Downloading(90_000_000, 100_000_000)
        assertEquals(SetupStage.BUILDING, vm.state.value.stage)
    }

    @Test fun theScreenNamesTheLearnersOwnTeacher() = runTest {
        profiles.saveAddressAs(AddressAs.MALE)
        assertEquals(Teacher.KHURRAM, viewModel().state.value.teacher)
    }

    @Test fun privacyCardShowsOnlyWhenTheVoiceRecordingFlagIsOn() = runTest {
        assertFalse(viewModel(uploadVoiceRecordings = false).state.value.showsPrivacyCard)
        assertTrue(viewModel(uploadVoiceRecordings = true).state.value.showsPrivacyCard)
    }

    @Test fun pauseCancelsAndKeepsTheProgressOnScreen() = runTest {
        val vm = viewModel()
        models.state.value = ModelState.Downloading(150_000_000, 299_000_000)
        vm.onIntent(VoiceSetupIntent.Pause)

        assertEquals(1, models.cancels)
        assertEquals(VoiceSetupPhase.PAUSED, vm.state.value.phase)
        assertEquals(150, vm.state.value.doneMb)
        assertNull(vm.state.value.minutesLeft)
        assertTrue(vm.state.value.canResume)

        vm.onIntent(VoiceSetupIntent.Resume)
        assertEquals(1, models.retries)
        assertEquals(VoiceSetupPhase.DOWNLOADING, vm.state.value.phase)
    }

    @Test fun mobileDataAsksWithTheSizeAndConfirmingStartsTheDownload() = runTest {
        val vm = viewModel()
        models.state.value = ModelState.NeedsConfirmation(299_431_364, onCellular = true)
        assertEquals(VoiceSetupPhase.CONFIRM_MOBILE_DATA, vm.state.value.phase)
        assertEquals(299, vm.state.value.totalMb)

        models.state.value = ModelState.NotInstalled
        vm.onIntent(VoiceSetupIntent.UseMobileData)
        assertEquals(listOf(false, true), models.ensureCalls)
    }

    @Test fun offlineIsAnErrorWithRetry() = runTest {
        val vm = viewModel()
        models.state.value = ModelState.Failed(ModelFailure.OFFLINE, canRetry = true)
        val state = vm.state.value
        assertEquals(VoiceSetupPhase.FAILED, state.phase)
        assertEquals(VoiceSetupProblem.OFFLINE, state.problem)
        assertTrue(state.isOffline && state.canRetry)
        assertFalse(state.showsTips)

        vm.onIntent(VoiceSetupIntent.Retry)
        assertEquals(1, models.retries)
    }

    @Test fun storageAndChecksumFailuresAreTheirOwnProblems() = runTest {
        val vm = viewModel()
        models.state.value = ModelState.Failed(ModelFailure.STORAGE, canRetry = true)
        assertEquals(VoiceSetupProblem.STORAGE, vm.state.value.problem)
        models.state.value = ModelState.Failed(ModelFailure.CHECKSUM, canRetry = true)
        assertEquals(VoiceSetupProblem.CHECKSUM, vm.state.value.problem)
    }

    @Test fun whenReadyTheTeacherGreetsThenTheLessonOpens() = runTest {
        val vm = viewModel()
        val effects = effectsOf(vm)
        models.state.value = FakeModelRepository.READY

        assertEquals(VoiceSetupPhase.READY, vm.state.value.phase)
        assertEquals(listOf<VoiceSetupEffect>(VoiceSetupEffect.CueTeacher(TeacherEvent.LESSON_START)), effects)

        advanceTimeBy(VoiceSetupViewModel.READY_GREETING_MS + 1)
        assertEquals(VoiceSetupEffect.OpenLesson("ا"), effects.last())
    }

    @Test fun closingDuringTheGreetingDoesNotOpenTheLesson() = runTest {
        val vm = viewModel()
        val effects = effectsOf(vm)
        models.state.value = FakeModelRepository.READY
        vm.onIntent(VoiceSetupIntent.Close)

        advanceTimeBy(VoiceSetupViewModel.READY_GREETING_MS + 1)
        assertEquals(VoiceSetupEffect.Closed, effects.last())
        assertFalse(effects.any { it is VoiceSetupEffect.OpenLesson })
    }

    @Test fun closeAndWaitForWifiGoBack() = runTest {
        val vm = viewModel()
        val effects = effectsOf(vm)
        vm.onIntent(VoiceSetupIntent.WaitForWifi)
        vm.onIntent(VoiceSetupIntent.Close)
        assertEquals(listOf<VoiceSetupEffect>(VoiceSetupEffect.Closed, VoiceSetupEffect.Closed), effects)
    }
}
