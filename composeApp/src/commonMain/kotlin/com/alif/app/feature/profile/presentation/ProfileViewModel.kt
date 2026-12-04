package com.alif.app.feature.profile.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.common.AppConfig
import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.repository.ProfileRepository
import com.alif.app.core.domain.usecase.SaveAddressAsUseCase
import com.alif.app.core.domain.usecase.SaveAgeGroupUseCase
import com.alif.app.core.domain.usecase.SaveTeacherUseCase
import com.alif.app.core.domain.usecase.SaveTeachingLanguageUseCase
import com.alif.app.core.domain.usecase.SignOutUseCase
import com.alif.app.core.platform.DeviceInfo
import com.alif.app.core.presentation.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/** Profile: shows the learner's saved preferences, lets them change each one, invites friends and signs out. */
class ProfileViewModel(
    profiles: ProfileRepository,
    deviceInfo: DeviceInfo,
    private val signOut: SignOutUseCase,
    private val saveTeacher: SaveTeacherUseCase,
    private val saveTeachingLanguage: SaveTeachingLanguageUseCase,
    private val saveAddressAs: SaveAddressAsUseCase,
    private val saveAgeGroup: SaveAgeGroupUseCase,
) : MviViewModel<ProfileState, ProfileIntent, ProfileEffect>(
    ProfileState(appVersion = deviceInfo.appVersion, inviteLink = AppConfig.INVITE_URL),
) {

    init {
        profiles.observeProfile().onEach(::showProfile).launchIn(viewModelScope)
    }

    override fun onIntent(intent: ProfileIntent) = when (intent) {
        ProfileIntent.TapTeacher -> openPicker(ProfileSetting.TEACHER)
        ProfileIntent.TapTeachingLanguage -> openPicker(ProfileSetting.LANGUAGE)
        ProfileIntent.TapAddressAs -> openPicker(ProfileSetting.ADDRESS)
        ProfileIntent.TapAgeGroup -> openPicker(ProfileSetting.AGE)
        is ProfileIntent.SelectChoice -> saveChoice(intent.choice)
        ProfileIntent.DismissPicker -> closePicker()
        ProfileIntent.TapInviteFriends -> sendEffect(ProfileEffect.ShareInvite)
        is ProfileIntent.TapSupportLink -> openSupportLink(intent.link)
        ProfileIntent.TapSignOut -> signOutOfAccount()
    }

    private fun showProfile(profile: UserProfile) = setState {
        copy(
            learnerName = profile.displayName?.trim()?.takeIf { it.isNotEmpty() },
            learnerEmail = profile.email,
            learnerPhotoUrl = profile.photoUrl,
            teacher = profile.teacher,
            teachingLanguage = profile.teachingLanguage,
            addressAs = profile.addressAs,
            ageGroup = profile.ageGroup,
        )
    }

    private fun openPicker(setting: ProfileSetting) =
        setState { copy(picker = ProfilePicker(setting, setting.choices(), selectedChoice(setting))) }

    private fun closePicker() = setState { copy(picker = null) }

    private fun saveChoice(choice: ProfileChoice) {
        if (currentState.picker?.isSaving != false) return
        setState { copy(picker = picker?.copy(selected = choice, isSaving = true, hasSaveError = false)) }
        viewModelScope.launch { finishSave(save(choice)) }
    }

    private suspend fun save(choice: ProfileChoice): AppResult<Unit> = when (choice) {
        is ProfileChoice.OfTeacher -> saveTeacher(choice.teacher)
        is ProfileChoice.OfLanguage -> saveTeachingLanguage(choice.language)
        is ProfileChoice.OfAddress -> saveAddressAs(choice.addressAs)
        is ProfileChoice.OfAge -> saveAgeGroup(choice.ageGroup)
    }

    private fun finishSave(result: AppResult<Unit>) = when (result) {
        is AppResult.Success -> closePicker()
        is AppResult.Failure -> setState { copy(picker = picker?.copy(isSaving = false, hasSaveError = true)) }
    }

    /** The saved answer as a sheet option; `null` when there is none yet (or it has no tile). */
    private fun selectedChoice(setting: ProfileSetting): ProfileChoice? = when (setting) {
        ProfileSetting.TEACHER -> ProfileChoice.OfTeacher(currentState.teacher)
        ProfileSetting.LANGUAGE -> ProfileChoice.OfLanguage(currentState.teachingLanguage)
        ProfileSetting.ADDRESS -> currentState.addressAs?.let(ProfileChoice::OfAddress)
        ProfileSetting.AGE -> currentState.ageGroup?.takeIf { it in AgeGroup.tiles }?.let(ProfileChoice::OfAge)
    }

    // TODO: open the store review, help, about, privacy and terms pages once their URLs are decided.
    private fun openSupportLink(link: SupportLink) = Unit

    private fun signOutOfAccount() {
        if (currentState.isSigningOut) return
        setState { copy(isSigningOut = true, hasSignOutError = false) }
        viewModelScope.launch { finishSignOut(signOut()) }
    }

    private fun finishSignOut(result: AppResult<Unit>) = when (result) {
        is AppResult.Success -> sendEffect(ProfileEffect.OpenSignIn)
        is AppResult.Failure -> setState { copy(isSigningOut = false, hasSignOutError = true) }
    }
}

/** Every option of a setting, in display order (ages match the onboarding tiles). */
private fun ProfileSetting.choices(): List<ProfileChoice> = when (this) {
    ProfileSetting.TEACHER -> Teacher.entries.map(ProfileChoice::OfTeacher)
    ProfileSetting.LANGUAGE -> TeachingLanguage.entries.map(ProfileChoice::OfLanguage)
    ProfileSetting.ADDRESS -> AddressAs.entries.map(ProfileChoice::OfAddress)
    ProfileSetting.AGE -> AgeGroup.tiles.map(ProfileChoice::OfAge)
}
