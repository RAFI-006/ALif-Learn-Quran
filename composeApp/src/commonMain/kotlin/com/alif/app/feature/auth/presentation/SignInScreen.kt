package com.alif.app.feature.auth.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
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
import com.alif.app.resources.img_crescent
import com.alif.app.resources.img_google_g
import com.alif.app.resources.img_skyline_wide
import com.alif.app.resources.img_sparkle
import com.alif.app.resources.sign_in_error
import com.alif.app.resources.sign_in_google
import com.alif.app.resources.sign_in_legal
import com.alif.app.resources.sign_in_privacy
import com.alif.app.resources.sign_in_terms
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SignInRoute(onOpenWelcome: () -> Unit, vm: SignInViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onOpenWelcome) } }
    SignInScreen(state, vm::onIntent)
}

/** Night sky with the logo arch, a mosque horizon and "Continue with Google" (Stitch: ALIF - Sign In). */
@Composable
fun SignInScreen(state: SignInState, onIntent: (SignInIntent) -> Unit) {
    AlifSystemBarsEffect(lightIcons = true)
    AlifScreen(background = AlifBrushes.Night) {
        AlifStarCanopy(
            color = AlifColors.GoldLight,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .offset(y = (-18).h)
                .requiredSize(420.r),
        )
        AlifScrollColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                .padding(horizontal = 20.w),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(32.h))
            SignInBrand()
            Spacer(Modifier.weight(1f))
            SignInHorizon()
            Spacer(Modifier.height(16.h))
            AlifSocialButton(
                text = stringResource(Res.string.sign_in_google),
                icon = painterResource(Res.drawable.img_google_g),
                onClick = { onIntent(SignInIntent.TapGoogle) },
                enabled = !state.isSigningIn,
            )
            if (state.hasError) SignInError()
            Spacer(Modifier.height(20.h))
            LegalText(onIntent)
            Spacer(Modifier.height(32.h))
        }
    }
}

@Composable
private fun SignInError() {
    Text(
        text = stringResource(Res.string.sign_in_error),
        style = MaterialTheme.typography.bodySmall,
        color = AlifColors.GoldPale,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 12.h),
    )
}

@Composable
private fun SignInBrand() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(Res.drawable.alif_logo_mark),
            contentDescription = stringResource(Res.string.cd_alif_logo),
            modifier = Modifier.size(116.r, 148.r),
        )
        Spacer(Modifier.height(24.h))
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

/** Crescent, two sparkles and the mosque skyline sitting on the horizon above the button. */
@Composable
private fun SignInHorizon() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.widthIn(max = 260.w).fillMaxWidth().height(56.h)) {
            Box(Modifier.align(Alignment.Center).size(56.r).background(AlifBrushes.GoldGlow))
            GoldArt(Res.drawable.img_crescent, Modifier.align(Alignment.Center).size(32.r))
            GoldArt(
                Res.drawable.img_sparkle,
                Modifier.align(Alignment.TopEnd).padding(end = 64.w).offset(y = (-4).h).size(12.r),
                AlifAlpha.SPARKLE,
            )
            GoldArt(
                Res.drawable.img_sparkle,
                Modifier.align(Alignment.TopStart).padding(start = 64.w, top = 20.h).size(10.r),
                AlifAlpha.SPARKLE_DIM,
            )
        }
        Spacer(Modifier.height(4.h))
        Image(
            painter = painterResource(Res.drawable.img_skyline_wide),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            colorFilter = ColorFilter.tint(AlifColors.Ivory),
            alpha = AlifAlpha.SKYLINE,
            modifier = Modifier.widthIn(max = 340.w).fillMaxWidth(),
        )
    }
}

@Composable
private fun GoldArt(art: DrawableResource, modifier: Modifier, alpha: Float = 1f) {
    Image(
        painter = painterResource(art),
        contentDescription = null,
        colorFilter = ColorFilter.tint(AlifColors.Gold),
        alpha = alpha,
        modifier = modifier,
    )
}

/** "By continuing, you agree to our Terms and Privacy Policy." with both names as links. */
@Composable
private fun LegalText(onIntent: (SignInIntent) -> Unit) {
    val terms = stringResource(Res.string.sign_in_terms)
    val privacy = stringResource(Res.string.sign_in_privacy)
    val sentence = stringResource(Res.string.sign_in_legal, terms, privacy)
    val text = remember(sentence, terms, privacy) {
        sentence.withLinks(
            terms to LinkAnnotation.Clickable(TERMS_TAG, LinkStyle) { onIntent(SignInIntent.TapTerms) },
            privacy to LinkAnnotation.Clickable(PRIVACY_TAG, LinkStyle) { onIntent(SignInIntent.TapPrivacy) },
        )
    }
    Text(
        text = text,
        style = MaterialTheme.typography.caption,
        color = AlifColors.IvoryFaint,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 16.w),
    )
}

private const val TERMS_TAG = "terms"
private const val PRIVACY_TAG = "privacy"
private val LinkStyle = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))

/** This sentence with each given part turned into a link (found by text, so it works in every language). */
private fun String.withLinks(vararg links: Pair<String, LinkAnnotation.Clickable>): AnnotatedString {
    val builder = AnnotatedString.Builder(this)
    links.forEach { (part, link) -> builder.linkPart(this, part, link) }
    return builder.toAnnotatedString()
}

private fun AnnotatedString.Builder.linkPart(sentence: String, part: String, link: LinkAnnotation.Clickable) {
    val start = sentence.indexOf(part)
    if (start >= 0) addLink(link, start, start + part.length)
}

private fun SignInEffect.handle(onOpenWelcome: () -> Unit) = when (this) {
    SignInEffect.OpenWelcome -> onOpenWelcome()
}

@Preview
@Composable
private fun SignInScreenPreview() = AlifTheme { SignInScreen(SignInState(hasError = true), onIntent = {}) }
