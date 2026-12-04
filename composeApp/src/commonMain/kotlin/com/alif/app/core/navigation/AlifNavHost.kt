package com.alif.app.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.alif.app.core.ui.theme.AlifMotion
import com.alif.app.feature.auth.presentation.SignInRoute
import com.alif.app.feature.lesson.presentation.LessonRoute
import com.alif.app.feature.lesson.presentation.VoiceSetupRoute
import com.alif.app.feature.micaccess.presentation.MicAccessRoute
import com.alif.app.feature.onboarding.presentation.AgeRoute
import com.alif.app.feature.onboarding.presentation.GenderRoute
import com.alif.app.feature.onboarding.presentation.LanguageRoute
import com.alif.app.feature.onboarding.presentation.WelcomeRoute
import com.alif.app.feature.splash.presentation.SplashRoute

/**
 * The only place that knows about navigation. Screens get plain callbacks (onOpenWelcome…),
 * so features don't depend on each other or on the NavController.
 */
@Composable
fun AlifNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Route.Splash,
        enterTransition = { pushIn() },
        exitTransition = { pushOut() },
        popEnterTransition = { popIn() },
        popExitTransition = { popOut() },
    ) {
        composable<Route.Splash>(exitTransition = { fadeOut(tween(AlifMotion.STANDARD_MS)) }) {
            SplashRoute(
                onOpenSignIn = { navController.startOver(Route.SignIn) },
                onOpenHome = { navController.startOver(Route.Main) },
            )
        }
        composable<Route.SignIn>(enterTransition = { fadeIn(tween(AlifMotion.EMPHASIZED_MS)) }) {
            SignInRoute(onOpenWelcome = { navController.startOver(Route.Welcome) })
        }
        composable<Route.Welcome> { WelcomeRoute(onOpenLanguage = { navController.navigate(Route.Language) }) }
        composable<Route.Language> {
            LanguageRoute(onBack = { navController.popBackStack() }, onOpenGender = { navController.navigate(Route.Gender) })
        }
        composable<Route.Gender> {
            GenderRoute(onBack = { navController.popBackStack() }, onOpenAge = { navController.navigate(Route.Age) })
        }
        composable<Route.Age> {
            AgeRoute(onBack = { navController.popBackStack() }, onOpenHome = { navController.startOver(Route.Main) })
        }
        composable<Route.Main>(enterTransition = { fadeIn(tween(AlifMotion.STANDARD_MS)) }) { MainTabs(navController) }
        composable<Route.MicAccess> { entry -> MicAccessDestination(entry, navController) }
        composable<Route.VoiceSetup> { entry -> VoiceSetupDestination(entry, navController) }
        composable<Route.Lesson> { entry -> LessonDestination(entry, navController) }
    }
}

@Composable
private fun MicAccessDestination(entry: NavBackStackEntry, navController: NavHostController) {
    val route = entry.toRoute<Route.MicAccess>()
    MicAccessRoute(glyph = route.glyph, onBack = { navController.popBackStack() }, onBackToLesson = { navController.popBackStack() })
}

@Composable
private fun LessonDestination(entry: NavBackStackEntry, navController: NavHostController) {
    val route = entry.toRoute<Route.Lesson>()
    LessonRoute(
        glyph = route.glyph,
        onClose = { navController.popBackStack() },
        onNext = { navController.openNextLetter(it) },
        onOpenMicAccess = { navController.navigate(Route.MicAccess(it)) },
        onOpenVoiceSetup = { navController.swapTo<Route.Lesson>(Route.VoiceSetup(it)) },
    )
}

@Composable
private fun VoiceSetupDestination(entry: NavBackStackEntry, navController: NavHostController) {
    val route = entry.toRoute<Route.VoiceSetup>()
    VoiceSetupRoute(
        glyph = route.glyph,
        onClose = { navController.popBackStack() },
        onOpenLesson = { navController.swapTo<Route.VoiceSetup>(Route.Lesson(it)) },
    )
}

/** Replaces the current [T] screen with [route], so Back skips it (voice setup ⇄ lesson). */
private inline fun <reified T : Route> NavHostController.swapTo(route: Route) = navigate(route) { popUpTo<T> { inclusive = true } }

/** Replaces this lesson with the next letter's, so Back returns to wherever the lesson was opened from. */
private fun NavHostController.openNextLetter(next: String?) {
    if (next != null) navigate(Route.Lesson(next)) { popUpTo<Route.Lesson> { inclusive = true } } else popBackStack()
}

/** Standard push: the new screen slides in over the full width, the old one drifts a little the same way. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.pushIn(): EnterTransition =
    slideIntoContainer(SlideDirection.Start, tween(AlifMotion.STANDARD_MS))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.pushOut(): ExitTransition =
    slideOutOfContainer(SlideDirection.Start, tween(AlifMotion.STANDARD_MS)) { it / AlifMotion.PARALLAX_FRACTION }

/** Standard pop: the reverse of [pushIn] / [pushOut]. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.popIn(): EnterTransition =
    slideIntoContainer(SlideDirection.End, tween(AlifMotion.STANDARD_MS)) { it / AlifMotion.PARALLAX_FRACTION }

private fun AnimatedContentTransitionScope<NavBackStackEntry>.popOut(): ExitTransition =
    slideOutOfContainer(SlideDirection.End, tween(AlifMotion.STANDARD_MS))
