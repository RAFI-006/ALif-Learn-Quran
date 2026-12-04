package com.alif.app.feature.home.presentation

import com.alif.app.core.common.AppConfig
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.domain.model.ArabicLetter
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState

/** Home for a learner's first visit: meet the teacher, see the path, start with Alif. */
data class HomeState(
    /** First name from the Google account; `null` = guest greeting. */
    val learnerName: String? = null,
    /** Google profile photo; `null` = show the initial instead. */
    val learnerPhotoUrl: String? = null,
    /** The teacher the learner picked; the card shows her or his name and role. */
    val teacher: Teacher = Teacher.Default,
    val unlockThreshold: Int = AppConfig.UNLOCK_THRESHOLD,
    val letterCount: Int = Alphabet.letters.size,
    val firstLetter: ArabicLetter = Alphabet.letters.first(),
) : UiState {
    val learnerInitial: String? get() = learnerName?.take(1)?.uppercase()
}

sealed interface HomeIntent : UiIntent {
    data object TapStartLesson : HomeIntent
    data object TapProfile : HomeIntent
}

sealed interface HomeEffect : UiEffect {
    data object OpenChapter : HomeEffect
    data object OpenProfile : HomeEffect
}
