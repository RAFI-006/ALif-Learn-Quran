package com.alif.app.feature.onboarding.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.cd_page_indicator
import com.alif.app.resources.common_next
import com.alif.app.resources.welcome_begin
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WelcomeRoute(onOpenLanguage: () -> Unit, vm: WelcomeViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onOpenLanguage) } }
    WelcomeScreen(state, vm::onIntent)
}

/**
 * Welcome — three swipeable intro pages (Stitch: ALIF - Welcome 1/3 … 3/3). The pager follows
 * `state.currentPage`; a finished swipe is reported back as [WelcomeIntent.SwipeToPage].
 * Page dots and the button stay pinned at the bottom.
 */
@Composable
fun WelcomeScreen(state: WelcomeState, onIntent: (WelcomeIntent) -> Unit) {
    val pagerState = rememberPagerState(initialPage = state.currentPage) { state.pages.size }
    LaunchedEffect(state.currentPage) { pagerState.animateScrollToPage(state.currentPage) }
    LaunchedEffect(pagerState) { snapshotFlow { pagerState.settledPage }.collect { onIntent(WelcomeIntent.SwipeToPage(it)) } }
    AlifSystemBarsEffect(lightIcons = false)
    AlifScreen(background = AlifColors.Parchment) {
        WelcomeAtmosphere()
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top,
            ) { index -> WelcomePageContent(state.pages[index]) }
            WelcomeFooter(state, onIntent)
        }
    }
}

/** Pale blue and gold light behind the status bar and the top of the plaque. */
@Composable
private fun WelcomeAtmosphere() {
    Column(Modifier.fillMaxWidth().background(AlifBrushes.WelcomeAtmosphere)) {
        Spacer(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)))
        Spacer(Modifier.height(224.h))
    }
}

@Composable
private fun WelcomeFooter(state: WelcomeState, onIntent: (WelcomeIntent) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 24.w, end = 24.w, top = 16.h, bottom = 24.h),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AlifPageDots(
            count = state.pages.size,
            current = state.currentPage,
            description = stringResource(Res.string.cd_page_indicator, state.currentPage + 1, state.pages.size),
        )
        Spacer(Modifier.height(12.h))
        AlifPrimaryButton(
            text = stringResource(state.buttonLabel),
            onClick = { onIntent(WelcomeIntent.TapNext) },
            hasArrow = state.isLastPage,
        )
    }
}

private val WelcomeState.buttonLabel: StringResource
    get() = if (isLastPage) Res.string.welcome_begin else Res.string.common_next

private fun WelcomeEffect.handle(onOpenLanguage: () -> Unit) = when (this) {
    WelcomeEffect.OpenLanguage -> onOpenLanguage()
}

@Preview
@Composable
private fun WelcomeScreenPreview() = AlifTheme { WelcomeScreen(WelcomeState(), onIntent = {}) }

@Preview
@Composable
private fun WelcomeScreenLastPagePreview() = AlifTheme {
    WelcomeScreen(WelcomeState(currentPage = 2, isLastPage = true), onIntent = {})
}
