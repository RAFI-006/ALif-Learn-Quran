package com.alif.app.feature.profile.presentation

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.repository.AuthRepository
import com.alif.app.core.domain.repository.ProfileRepository
import com.alif.app.core.domain.usecase.SaveAddressAsUseCase
import com.alif.app.core.domain.usecase.SaveAgeGroupUseCase
import com.alif.app.core.domain.usecase.SaveTeacherUseCase
import com.alif.app.core.domain.usecase.SaveTeachingLanguageUseCase
import com.alif.app.core.domain.usecase.SignOutUseCase
import com.alif.app.core.platform.DeviceInfo
import com.alif.app.core.sync.SyncManager
import com.alif.app.core.sync.SyncReport
import com.alif.app.testing.FakeAuthRepository
import com.alif.app.testing.FakeProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class ProfileViewModelTest {
    private val profiles = FakeProfileRepository(
        UserProfile(teachingLanguage = TeachingLanguage.HINDI, addressAs = AddressAs.FEMALE, ageGroup = AgeGroup.AGE_25_TO_39),
    )
    private val device = DeviceInfo(appVersion = "1.2.3", platform = DeviceInfo.PLATFORM_ANDROID, deviceModel = null, osVersion = null)
    private var auth: AuthRepository = FakeAuthRepository(FakeAuthRepository.TEST_USER)
    private var saving: ProfileRepository = profiles
    private val vm by lazy {
        ProfileViewModel(
            profiles,
            device,
            SignOutUseCase(SyncManager { AppResult.Success(SyncReport()) }, auth),
            SaveTeacherUseCase(saving),
            SaveTeachingLanguageUseCase(saving),
            SaveAddressAsUseCase(saving),
            SaveAgeGroupUseCase(saving),
        )
    }

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun effectsOf(intent: ProfileIntent): List<ProfileEffect> {
        val effects = mutableListOf<ProfileEffect>()
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.toList(effects) }
            vm.onIntent(intent)
        }
        return effects
    }

    @Test fun showsTheSavedAnswersAndAppVersion() {
        val state = vm.state.value
        assertEquals(TeachingLanguage.HINDI, state.teachingLanguage)
        assertEquals(AddressAs.FEMALE, state.addressAs)
        assertEquals(AgeGroup.AGE_25_TO_39, state.ageGroup)
        assertEquals("1.2.3", state.appVersion)
    }

    @Test fun followsProfileChanges() = runTest {
        vm.state.value
        profiles.saveAgeGroup(null)
        assertNull(vm.state.value.ageGroup)
    }

    @Test fun signOutOpensSignIn() {
        assertEquals(listOf<ProfileEffect>(ProfileEffect.OpenSignIn), effectsOf(ProfileIntent.TapSignOut))
        assertNull(auth.currentUser.value)
        assertFalse(vm.state.value.hasSignOutError)
    }

    @Test fun failedSignOutShowsTheErrorAndStays() {
        auth = FailingSignOut()
        assertTrue(effectsOf(ProfileIntent.TapSignOut).isEmpty())
        assertTrue(vm.state.value.hasSignOutError)
        assertFalse(vm.state.value.isSigningOut)
    }

    @Test fun tappingARowOpensItsPickerWithTheSavedAnswerTicked() {
        vm.onIntent(ProfileIntent.TapTeachingLanguage)
        val picker = vm.state.value.picker
        assertEquals(ProfileSetting.LANGUAGE, picker?.setting)
        assertEquals(TeachingLanguage.entries.size, picker?.choices?.size)
        assertEquals(ProfileChoice.OfLanguage(TeachingLanguage.HINDI), picker?.selected)
    }

    @Test fun pickingAnOptionSavesItAndClosesTheSheet() {
        vm.onIntent(ProfileIntent.TapAgeGroup)
        vm.onIntent(ProfileIntent.SelectChoice(ProfileChoice.OfAge(AgeGroup.AGE_40_TO_59)))
        assertEquals(AgeGroup.AGE_40_TO_59, profiles.profile.value.ageGroup)
        assertEquals(AgeGroup.AGE_40_TO_59, vm.state.value.ageGroup)
        assertNull(vm.state.value.picker)
    }

    @Test fun pickingATeacherSavesIt() {
        vm.onIntent(ProfileIntent.TapTeacher)
        vm.onIntent(ProfileIntent.SelectChoice(ProfileChoice.OfTeacher(Teacher.KHURRAM)))
        assertEquals(Teacher.KHURRAM, vm.state.value.teacher)
    }

    @Test fun failedSaveKeepsTheSheetOpenWithAnError() {
        saving = FailingSaves(profiles)
        vm.onIntent(ProfileIntent.TapAddressAs)
        vm.onIntent(ProfileIntent.SelectChoice(ProfileChoice.OfAddress(AddressAs.MALE)))
        assertTrue(vm.state.value.picker?.hasSaveError == true)
        assertEquals(AddressAs.FEMALE, vm.state.value.addressAs)
    }

    @Test fun dismissClosesThePicker() {
        vm.onIntent(ProfileIntent.TapAddressAs)
        vm.onIntent(ProfileIntent.DismissPicker)
        assertNull(vm.state.value.picker)
    }

    @Test fun inviteOpensTheShareSheetWithTheInviteLink() {
        assertEquals(listOf<ProfileEffect>(ProfileEffect.ShareInvite), effectsOf(ProfileIntent.TapInviteFriends))
        assertTrue(vm.state.value.inviteLink.isNotBlank())
    }

    @Test fun showsTheGoogleAccountReadOnly() {
        profiles.profile.value = profiles.profile.value.copy(displayName = "Sara Ahmed", email = "sara@example.com", photoUrl = "https://photo")
        val state = vm.state.value
        assertEquals("Sara Ahmed", state.learnerName)
        assertEquals("sara@example.com", state.learnerEmail)
        assertEquals("https://photo", state.learnerPhotoUrl)
        assertEquals("S", state.learnerInitial)
        assertTrue(state.hasAccountDetails)
    }

    @Test fun hidesTheAccountHeaderWithoutAName() = assertFalse(vm.state.value.hasAccountDetails)

    @Test fun supportSectionIsHiddenForNow() = assertFalse(vm.state.value.hasSupportLinks)

    /** Every save fails (e.g. the database is full). */
    private class FailingSaves(private val real: FakeProfileRepository) : ProfileRepository by real {
        override suspend fun saveAddressAs(addressAs: AddressAs): AppResult<Unit> = AppResult.Failure(AppError.Storage("full"))
    }

    /** Signed in, but signing out fails (e.g. the auth SDK throws). */
    private class FailingSignOut(private val real: FakeAuthRepository = FakeAuthRepository(FakeAuthRepository.TEST_USER)) : AuthRepository by real {
        override suspend fun signOut(clearLocalData: Boolean): AppResult<Unit> = AppResult.Failure(AppError.Auth("failed"))
    }
}
