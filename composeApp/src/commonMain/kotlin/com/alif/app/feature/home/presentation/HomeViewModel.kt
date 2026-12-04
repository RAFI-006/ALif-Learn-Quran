package com.alif.app.feature.home.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.repository.ProfileRepository
import com.alif.app.core.presentation.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Home (first visit): greets the learner by their Google name and photo and shows their chosen teacher;
 * "Start" and the avatar switch to the Learn and Profile tabs. Lessons always start from the Chapter tab, so "Start" opens the chapter rather than a lesson.
 */
class HomeViewModel(profiles: ProfileRepository) : MviViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    init {
        profiles.observeProfile().onEach(::showLearner).launchIn(viewModelScope)
    }

    override fun onIntent(intent: HomeIntent) = when (intent) {
        HomeIntent.TapStartLesson -> openChapter()
        HomeIntent.TapProfile -> openProfile()
    }

    private fun showLearner(profile: UserProfile) =
        setState { copy(learnerName = profile.firstName, learnerPhotoUrl = profile.photoUrl, teacher = profile.teacher) }

    private fun openChapter() = sendEffect(HomeEffect.OpenChapter)

    private fun openProfile() = sendEffect(HomeEffect.OpenProfile)
}
