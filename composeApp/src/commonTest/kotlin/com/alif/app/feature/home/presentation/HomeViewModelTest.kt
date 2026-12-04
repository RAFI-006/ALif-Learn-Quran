package com.alif.app.feature.home.presentation

import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.testing.FakeProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Greets the learner by their Google name; lessons start only from the Chapter tab, so "Start" goes there too. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val profiles = FakeProfileRepository()
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test fun startOpensTheChapterNotALesson() = runTest {
        val vm = HomeViewModel(profiles)
        val effects = mutableListOf<HomeEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.collect { effects += it } }
        vm.onIntent(HomeIntent.TapStartLesson)
        assertEquals(listOf<HomeEffect>(HomeEffect.OpenChapter), effects)
    }

    @Test fun avatarOpensProfile() = runTest {
        val vm = HomeViewModel(profiles)
        val effects = mutableListOf<HomeEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.collect { effects += it } }
        vm.onIntent(HomeIntent.TapProfile)
        assertEquals(listOf<HomeEffect>(HomeEffect.OpenProfile), effects)
    }

    @Test fun greetsByFirstNameWithTheGooglePhoto() {
        profiles.profile.value = UserProfile(displayName = "  Rafi Uddin ", photoUrl = "https://photo")
        val state = HomeViewModel(profiles).state.value
        assertEquals("Rafi", state.learnerName)
        assertEquals("R", state.learnerInitial)
        assertEquals("https://photo", state.learnerPhotoUrl)
    }

    @Test fun showsTheChosenTeacher() {
        profiles.profile.value = UserProfile(teacher = Teacher.KHURRAM)
        assertEquals(Teacher.KHURRAM, HomeViewModel(profiles).state.value.teacher)
    }

    @Test fun guestGreetingWithoutAName() {
        val state = HomeViewModel(profiles).state.value
        assertNull(state.learnerName)
        assertNull(state.learnerPhotoUrl)
    }
}
