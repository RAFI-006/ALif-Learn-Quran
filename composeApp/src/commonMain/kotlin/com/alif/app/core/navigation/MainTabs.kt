package com.alif.app.core.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.system.AlifBackHandler
import com.alif.app.core.ui.theme.*
import com.alif.app.feature.chapter.presentation.ChapterRoute
import com.alif.app.feature.home.presentation.HomeRoute
import com.alif.app.feature.profile.presentation.ProfileRoute
import com.alif.app.resources.Res
import com.alif.app.resources.ic_home
import com.alif.app.resources.ic_menu_book
import com.alif.app.resources.ic_person
import com.alif.app.resources.tab_home
import com.alif.app.resources.tab_learn
import com.alif.app.resources.tab_profile

/** The main bar's tabs, in display order. */
enum class MainTab(val tab: AlifTab) {
    HOME(AlifTab(Res.string.tab_home, Res.drawable.ic_home)),
    LEARN(AlifTab(Res.string.tab_learn, Res.drawable.ic_menu_book)),
    PROFILE(AlifTab(Res.string.tab_profile, Res.drawable.ic_person)),
}

/**
 * The main screen: Home · Learn · Profile behind one bottom bar that never moves. Switching tabs is a quick
 * fade-through, not a screen push. Each tab keeps its ViewModel (scoped to this back-stack entry), so its data
 * is already there, and keeps its scroll position. Lessons and sign-out still go through the NavHost.
 * Back on Learn or Profile returns to Home; back on Home leaves the app.
 */
@Composable
fun MainTabs(navController: NavHostController) {
    var selected by rememberSaveable { mutableStateOf(MainTab.HOME) }
    val bar = remember { MainTab.entries.map(MainTab::tab) }
    val tabStates = rememberSaveableStateHolder()
    AlifBackHandler(enabled = selected != MainTab.HOME, onBack = { selected = MainTab.HOME })
    AlifScreen(background = AlifColors.Parchment) {
        Column(Modifier.fillMaxSize()) {
            AnimatedContent(selected, Modifier.weight(1f), transitionSpec = { fadeThrough() }, label = "tabs") { tab ->
                tabStates.SaveableStateProvider(tab) { TabContent(tab, navController, onSelect = { selected = it }) }
            }
            AlifBottomBar(tabs = bar, selectedIndex = selected.ordinal, onSelect = { selected = MainTab.entries[it] })
        }
    }
}

@Composable
private fun TabContent(tab: MainTab, navController: NavHostController, onSelect: (MainTab) -> Unit) = Box(Modifier.fillMaxSize()) {
    when (tab) {
        MainTab.HOME -> HomeRoute(onOpenChapter = { onSelect(MainTab.LEARN) }, onOpenProfile = { onSelect(MainTab.PROFILE) })
        MainTab.LEARN -> ChapterRoute(
            onBack = { onSelect(MainTab.HOME) },
            onOpenLesson = { navController.navigate(Route.Lesson(it)) },
            onOpenVoiceSetup = { navController.navigate(Route.VoiceSetup(it)) },
        )
        MainTab.PROFILE -> ProfileRoute(onOpenSignIn = { navController.startOver(Route.SignIn) })
    }
}

/** Material "fade through": the old tab fades out quickly, then the new one fades in; never two full screens at once for long. */
private fun AnimatedContentTransitionScope<MainTab>.fadeThrough(): ContentTransform =
    fadeIn(tween(AlifMotion.TAB_FADE_IN_MS, delayMillis = AlifMotion.TAB_FADE_OUT_MS)) togetherWith
        fadeOut(tween(AlifMotion.TAB_FADE_OUT_MS))

/** Opens [route] as the only screen, so Back leaves the app. */
internal fun NavHostController.startOver(route: Route) = navigate(route) { popUpTo(graph.id) { inclusive = true } }
