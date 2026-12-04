package com.alif.app.feature.onboarding.presentation

import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState

/** The intro pages, in order (Stitch: ALIF - Welcome 1/3 Iqra, 2/3 Seeking Knowledge, 3/3 Meet ALIF). */
enum class WelcomePage { IQRA, KNOWLEDGE, MEET_ALIF }

/** [isLastPage] switches the button from "Next" to "Begin my journey". */
data class WelcomeState(
    val pages: List<WelcomePage> = WelcomePage.entries,
    val currentPage: Int = 0,
    val isLastPage: Boolean = false,
) : UiState

sealed interface WelcomeIntent : UiIntent {
    data object TapNext : WelcomeIntent
    data class SwipeToPage(val page: Int) : WelcomeIntent
}

sealed interface WelcomeEffect : UiEffect {
    data object OpenLanguage : WelcomeEffect
}
