package com.alif.app.feature.micaccess.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.alif_logo_mark
import com.alif.app.resources.cd_back
import com.alif.app.resources.ic_arrow_back
import com.alif.app.resources.ic_graphic_eq
import com.alif.app.resources.ic_mic
import com.alif.app.resources.ic_security
import com.alif.app.resources.mic_allow
import com.alif.app.resources.mic_blocked
import com.alif.app.resources.mic_change_later
import com.alif.app.resources.mic_denied
import com.alif.app.resources.mic_eyebrow
import com.alif.app.resources.mic_not_now
import com.alif.app.resources.mic_open_settings
import com.alif.app.resources.mic_private_body
import com.alif.app.resources.mic_private_title
import com.alif.app.resources.mic_quiet_body
import com.alif.app.resources.mic_quiet_title
import com.alif.app.resources.mic_skip
import com.alif.app.resources.mic_subtitle
import com.alif.app.resources.mic_tap_body
import com.alif.app.resources.mic_tap_title
import com.alif.app.resources.mic_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MicAccessRoute(
    glyph: String,
    onBack: () -> Unit,
    onBackToLesson: () -> Unit,
    vm: MicAccessViewModel = koinViewModel { parametersOf(glyph) },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onBack, onBackToLesson) } }
    LifecycleResumeEffect(Unit) {
        vm.onIntent(MicAccessIntent.ReturnToScreen)
        onPauseOrDispose { }
    }
    MicAccessScreen(state, vm::onIntent)
}

/** At the first Say attempt, after the model download (Stitch: ALIF - Microphone Access). */
@Composable
fun MicAccessScreen(state: MicAccessState, onIntent: (MicAccessIntent) -> Unit) {
    AlifSystemBarsEffect(lightIcons = false)
    AlifScreen(background = AlifColors.Parchment) {
        Box(Modifier.fillMaxWidth().height(200.h).background(AlifBrushes.HomeCanopy))
        AlifScrollColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                .padding(horizontal = 20.w),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TopBar(onIntent)
            Spacer(Modifier.height(8.h))
            MihrabHero()
            Spacer(Modifier.height(32.h))
            Intro()
            Spacer(Modifier.height(24.h))
            Spacer(Modifier.weight(1f))
            AssuranceCard()
            Spacer(Modifier.height(24.h))
            Actions(state, onIntent)
            Spacer(Modifier.height(8.h))
        }
    }
}

@Composable
private fun TopBar(onIntent: (MicAccessIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(52.h),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlifIconButton(
            icon = Res.drawable.ic_arrow_back,
            contentDescription = stringResource(Res.string.cd_back),
            onClick = { onIntent(MicAccessIntent.TapBack) },
            tint = AlifColors.DeepLapis,
            modifier = Modifier.dropShadow(CircleShape, AlifShadows.Small).background(AlifColors.White, CircleShape),
        )
        QuietLink(Res.string.mic_not_now, onClick = { onIntent(MicAccessIntent.TapSkip) }, color = AlifColors.Slate)
    }
}

/** Night mihrab with the khatam watermark, a dashed gold rim and the ALIF mark in the middle. */
@Composable
private fun MihrabHero() {
    val shape = archShape(top = 118.r, bottom = 24.r)
    Box(
        modifier = Modifier
            .size(width = 236.r, height = 256.r)
            .dropShadow(shape, AlifShadows.Hero)
            .clip(shape)
            .background(AlifBrushes.Night),
        contentAlignment = Alignment.Center,
    ) {
        AlifKhatamWatermark(color = AlifColors.Parchment, alpha = AlifAlpha.ARCH_PATTERN, modifier = Modifier.fillMaxSize())
        Box(
            Modifier
                .fillMaxSize()
                .padding(3.r)
                .dashedRim(archShape(top = 115.r, bottom = 21.r), AlifColors.GoldRimInner, width = 1.2.r, dash = 3.r),
        )
        Image(
            painter = painterResource(Res.drawable.alif_logo_mark),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(144.r).clip(RoundedCornerShape(16.r)),
        )
    }
}

@Composable
private fun Intro() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.w)) {
        Text(stringResource(Res.string.mic_eyebrow), style = MaterialTheme.typography.eyebrow, color = AlifColors.Lapis)
        Spacer(Modifier.height(6.h))
        Text(
            text = stringResource(Res.string.mic_title),
            style = MaterialTheme.typography.displayMedium,
            color = AlifColors.Charcoal,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(8.h))
        Text(
            text = stringResource(Res.string.mic_subtitle),
            style = MaterialTheme.typography.bodyRelaxed,
            color = AlifColors.Slate,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 310.w),
        )
    }
}

/** Why it's safe: on the phone, only when tapped, and a tip for good recordings. */
@Composable
private fun AssuranceCard() {
    val shape = RoundedCornerShape(24.r)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(shape, AlifShadows.Soft)
            .clip(shape)
            .background(AlifColors.White)
            .padding(16.r),
        verticalArrangement = Arrangement.spacedBy(14.h),
    ) {
        AssuranceRow(Res.drawable.ic_security, Res.string.mic_private_title, Res.string.mic_private_body)
        CardDivider()
        AssuranceRow(Res.drawable.ic_mic, Res.string.mic_tap_title, Res.string.mic_tap_body)
        CardDivider()
        AssuranceRow(Res.drawable.ic_graphic_eq, Res.string.mic_quiet_title, Res.string.mic_quiet_body)
    }
}

@Composable
private fun AssuranceRow(icon: DrawableResource, title: StringResource, body: StringResource) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.w), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier.size(40.r).clip(RoundedCornerShape(12.r)).background(AlifColors.Ivory),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = AlifColors.DeepLapis, modifier = Modifier.size(20.r))
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium, color = AlifColors.Charcoal)
            Spacer(Modifier.height(2.h))
            Text(stringResource(body), style = MaterialTheme.typography.bodySmall, color = AlifColors.Slate)
        }
    }
}

@Composable
private fun CardDivider() = Box(Modifier.fillMaxWidth().height(1.h).background(AlifColors.Stone))

@Composable
private fun Actions(state: MicAccessState, onIntent: (MicAccessIntent) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        state.problemText?.let { ProblemText(stringResource(it)) }
        AlifPrimaryButton(
            text = stringResource(if (state.isBlocked) Res.string.mic_open_settings else Res.string.mic_allow),
            onClick = { onIntent(MicAccessIntent.TapAllow) },
            enabled = !state.isAsking,
            leadingIcon = Res.drawable.ic_mic,
        )
        Spacer(Modifier.height(6.h))
        QuietLink(Res.string.mic_skip, onClick = { onIntent(MicAccessIntent.TapSkip) }, color = AlifColors.DeepLapis)
        Text(
            text = stringResource(Res.string.mic_change_later),
            style = MaterialTheme.typography.caption,
            color = AlifColors.Graphite,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProblemText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = AlifColors.Error,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(bottom = 12.h, start = 8.w, end = 8.w),
    )
}

/** Text-only button ("Not now", "I'll listen and write for now"). */
@Composable
private fun QuietLink(text: StringResource, onClick: () -> Unit, color: Color) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.titleSmall,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.w, vertical = 10.h),
    )
}

/** Why the last "Allow" didn't work, if it didn't. */
private val MicAccessState.problemText: StringResource?
    get() = when (askResult) {
        MicAskResult.NOT_ASKED -> null
        MicAskResult.DENIED -> Res.string.mic_denied
        MicAskResult.BLOCKED -> Res.string.mic_blocked
    }

/** Mihrab outline: a round top and softly rounded foot. */
private fun archShape(top: Dp, bottom: Dp): Shape =
    RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)

private fun Modifier.dashedRim(shape: Shape, color: Color, width: Dp, dash: Dp): Modifier = drawBehind {
    val stroke = Stroke(width = width.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), dash.toPx() * 2 / 3)))
    drawOutline(shape.createOutline(size, layoutDirection, this), color, style = stroke)
}

private fun MicAccessEffect.handle(onBack: () -> Unit, onBackToLesson: () -> Unit) = when (this) {
    MicAccessEffect.GoBack -> onBack()
    MicAccessEffect.BackToLesson -> onBackToLesson()
}

@Preview
@Composable
private fun MicAccessScreenPreview() = AlifTheme { MicAccessScreen(MicAccessState(glyph = "ا"), onIntent = {}) }

@Preview
@Composable
private fun MicAccessScreenBlockedPreview() =
    AlifTheme { MicAccessScreen(MicAccessState(glyph = "ا", askResult = MicAskResult.BLOCKED), onIntent = {}) }
