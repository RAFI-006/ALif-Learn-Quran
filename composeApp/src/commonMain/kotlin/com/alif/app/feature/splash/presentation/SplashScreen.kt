package com.alif.app.feature.splash.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.alif_logo_mark
import com.alif.app.resources.brand_tagline
import com.alif.app.resources.brand_wordmark
import com.alif.app.resources.cd_alif_logo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SplashRoute(
    onOpenSignIn: () -> Unit,
    onOpenHome: () -> Unit,
    vm: SplashViewModel = koinViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onOpenSignIn, onOpenHome) } }
    SplashScreen(state)
}

/**
 * Continues the system splash (same navy, same logo, same size and position — see AlifDimens),
 * then fades the wordmark in underneath.
 */
@Composable
fun SplashScreen(state: SplashState) {
    AlifSystemBarsEffect(lightIcons = true)
    AlifScreen(background = AlifColors.LaunchNavy) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            Image(
                painter = painterResource(Res.drawable.alif_logo_mark),
                contentDescription = stringResource(Res.string.cd_alif_logo),
                modifier = Modifier.size(AlifDimens.LaunchLogoWidth, AlifDimens.LaunchLogoHeight),
            )
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                SplashBrand(visible = state.isBrandVisible)
            }
        }
    }
}

@Composable
private fun SplashBrand(visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(AlifMotion.EMPHASIZED_MS)) +
            slideInVertically(tween(AlifMotion.EMPHASIZED_MS)) { it / AlifMotion.SLIDE_FRACTION },
    ) {
        Column(
            modifier = Modifier.padding(top = 28.h, start = 20.w, end = 20.w),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(Res.string.brand_wordmark), style = MaterialTheme.typography.wordmark, color = AlifColors.Ivory)
            Spacer(Modifier.height(8.h))
            Text(
                text = stringResource(Res.string.brand_tagline),
                style = MaterialTheme.typography.tagline,
                color = AlifColors.IvoryMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun SplashEffect.handle(onOpenSignIn: () -> Unit, onOpenHome: () -> Unit) = when (this) {
    SplashEffect.OpenSignIn -> onOpenSignIn()
    SplashEffect.OpenHome -> onOpenHome()
}

@Preview
@Composable
private fun SplashScreenPreview() = AlifTheme { SplashScreen(SplashState(isBrandVisible = true)) }
