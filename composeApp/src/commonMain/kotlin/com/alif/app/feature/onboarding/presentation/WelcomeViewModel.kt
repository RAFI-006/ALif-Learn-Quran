package com.alif.app.feature.onboarding.presentation

import com.alif.app.core.presentation.MviViewModel

/** Three intro pages: "Next" moves through them (swiping works too); the last page opens the first onboarding step. */
class WelcomeViewModel : MviViewModel<WelcomeState, WelcomeIntent, WelcomeEffect>(WelcomeState()) {

    override fun onIntent(intent: WelcomeIntent) = when (intent) {
        WelcomeIntent.TapNext -> goForward()
        is WelcomeIntent.SwipeToPage -> showPage(intent.page)
    }

    private fun goForward() =
        if (currentState.isLastPage) sendEffect(WelcomeEffect.OpenLanguage) else showPage(currentState.currentPage + 1)

    private fun showPage(page: Int) = setState { withPage(page.coerceIn(pages.indices)) }

    private fun WelcomeState.withPage(page: Int) = copy(currentPage = page, isLastPage = page == pages.lastIndex)
}
