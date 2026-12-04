package com.alif.app.feature.onboarding.presentation

import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.usecase.GetProfileUseCase
import com.alif.app.feature.onboarding.domain.CompleteOnboardingUseCase
import com.alif.app.testing.FakeProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AgeViewModelTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(profiles: FakeProfileRepository) =
        AgeViewModel(GetProfileUseCase(profiles), CompleteOnboardingUseCase(profiles))

    @Test fun tilesDoNotIncludePreferNotToSay() {
        val state = viewModel(FakeProfileRepository()).state.value
        assertFalse(AgeGroup.PREFER_NOT_TO_SAY in state.ages)
        assertEquals(6, state.ages.size)
    }

    @Test fun continueIsDisabledUntilATileIsPicked() {
        val vm = viewModel(FakeProfileRepository())
        assertFalse(vm.state.value.canContinue)
        vm.onIntent(AgeIntent.SelectAge(AgeGroup.AGE_25_TO_39))
        assertTrue(vm.state.value.canContinue)
    }

    @Test fun selectedAgeIsSavedOnContinue() {
        val profiles = FakeProfileRepository()
        val vm = viewModel(profiles)
        vm.onIntent(AgeIntent.SelectAge(AgeGroup.AGE_25_TO_39))
        vm.onIntent(AgeIntent.TapContinue)
        assertEquals(AgeGroup.AGE_25_TO_39, profiles.profile.value.ageGroup)
        assertTrue(profiles.profile.value.onboarded)
    }

    @Test fun savedPreferNotToSayRestoresAsNoSelection() {
        val vm = viewModel(FakeProfileRepository(UserProfile(ageGroup = AgeGroup.PREFER_NOT_TO_SAY)))
        assertEquals(null, vm.state.value.selected)
        assertFalse(vm.state.value.canContinue)
    }

    @Test fun schemaIdsMatchTheDataSchema() {
        val ids = AgeGroup.entries.map { it.id }
        assertEquals(listOf("under_13", "13_17", "18_24", "25_39", "40_59", "60_plus", "prefer_not_to_say"), ids)
    }
}
