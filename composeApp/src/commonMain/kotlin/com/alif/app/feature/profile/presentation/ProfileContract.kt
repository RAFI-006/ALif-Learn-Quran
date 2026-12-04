package com.alif.app.feature.profile.presentation

import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState

/** Rows of the "Support & community" card, in display order. */
enum class SupportLink { RATE, HELP, ABOUT, PRIVACY, TERMS }

/** The "Your learning" settings that open a picker sheet. */
enum class ProfileSetting { TEACHER, LANGUAGE, ADDRESS, AGE }

/** One option in a picker sheet. */
sealed interface ProfileChoice {
    data class OfTeacher(val teacher: Teacher) : ProfileChoice
    data class OfLanguage(val language: TeachingLanguage) : ProfileChoice
    data class OfAddress(val addressAs: AddressAs) : ProfileChoice
    data class OfAge(val ageGroup: AgeGroup) : ProfileChoice
}

/** The open picker sheet: its options, the saved one (ticked), and whether the last save failed. */
data class ProfilePicker(
    val setting: ProfileSetting,
    val choices: List<ProfileChoice>,
    val selected: ProfileChoice?,
    val isSaving: Boolean = false,
    val hasSaveError: Boolean = false,
)

/** Profile (Stitch: ALIF - Profile): learning preferences, Sadaqah Jariyah invite, sign out. */
data class ProfileState(
    /** From the Google account, shown read-only (no editing in the app). `null` = not known. */
    val learnerName: String? = null,
    val learnerEmail: String? = null,
    val learnerPhotoUrl: String? = null,
    val teacher: Teacher = Teacher.Default,
    val teachingLanguage: TeachingLanguage = TeachingLanguage.Default,
    /** `null` = not answered in onboarding yet. */
    val addressAs: AddressAs? = null,
    /** `null` = not answered in onboarding yet. */
    val ageGroup: AgeGroup? = null,
    /** `null` = no sheet open. */
    val picker: ProfilePicker? = null,
    /** TODO: show SupportLink.entries again once the store page and the help/about/legal URLs exist. */
    val supportLinks: List<SupportLink> = emptyList(),
    val inviteLink: String = "",
    val appVersion: String = "",
    val isSigningOut: Boolean = false,
    val hasSignOutError: Boolean = false,
) : UiState {
    val learnerInitial: String? get() = learnerName?.take(1)?.uppercase()
    val hasAccountDetails: Boolean get() = learnerName != null || learnerEmail != null
    val hasSupportLinks: Boolean get() = supportLinks.isNotEmpty()
}

sealed interface ProfileIntent : UiIntent {
    data object TapTeacher : ProfileIntent
    data object TapTeachingLanguage : ProfileIntent
    data object TapAddressAs : ProfileIntent
    data object TapAgeGroup : ProfileIntent
    data class SelectChoice(val choice: ProfileChoice) : ProfileIntent
    data object DismissPicker : ProfileIntent
    data object TapInviteFriends : ProfileIntent
    data class TapSupportLink(val link: SupportLink) : ProfileIntent
    data object TapSignOut : ProfileIntent
}

sealed interface ProfileEffect : UiEffect {
    data object OpenSignIn : ProfileEffect

    /** Open the system share sheet with the invite message (the text is a string resource, so the UI builds it). */
    data object ShareInvite : ProfileEffect
}
