package com.alif.app.feature.lesson.presentation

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.ui.avatar.TeacherCues
import com.alif.app.core.ui.avatar.rememberTeacherCues
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.cd_close_voice_setup
import com.alif.app.resources.ic_close
import com.alif.app.resources.ic_graphic_eq
import com.alif.app.resources.ic_lock
import com.alif.app.resources.voice_setup_did_you_know
import com.alif.app.resources.voice_setup_explain
import com.alif.app.resources.voice_setup_eyebrow
import com.alif.app.resources.voice_setup_privacy_body
import com.alif.app.resources.voice_setup_privacy_title
import com.alif.app.resources.voice_setup_studio
import com.alif.app.resources.voice_setup_while_you_wait
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Offline Voice Setup before a lesson: closes back to the chapter, or hands over to the lesson when ready. */
@Composable
fun VoiceSetupRoute(
    glyph: String,
    onClose: () -> Unit,
    onOpenLesson: (String) -> Unit,
    vm: VoiceSetupViewModel = koinViewModel { parametersOf(glyph) },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val cues = rememberTeacherCues()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onClose, onOpenLesson, cues) } }
    VoiceSetupScreen(state, vm::onIntent, cues)
}

/** Stitch: ALIF - Offline Voice Setup — night card with the avatar being built, tips, actions. */
@Composable
fun VoiceSetupScreen(
    state: VoiceSetupState,
    onIntent: (VoiceSetupIntent) -> Unit,
    teacherCues: TeacherCues = rememberTeacherCues(),
) {
    AlifSystemBarsEffect(lightIcons = false)
    AlifScreen(background = AlifColors.Parchment) {
        AlifScrollColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                .padding(horizontal = 20.w, vertical = 8.h),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SetupTopBar(onIntent)
            NightCard(state, onIntent, teacherCues)
            Text(
                text = stringResource(Res.string.voice_setup_explain, state.teacherName()),
                style = MaterialTheme.typography.bodyMedium,
                color = AlifColors.Slate,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.w, vertical = 16.h),
            )
            if (state.showsTips) WhileYouWait(state)
            Spacer(Modifier.height(24.h))
            Spacer(Modifier.weight(1f))
            SetupActions(state, onIntent)
        }
    }
}

// ---------------------------------------------------------------- top bar

@Composable
private fun SetupTopBar(onIntent: (VoiceSetupIntent) -> Unit) {
    val close = stringResource(Res.string.cd_close_voice_setup)
    Row(Modifier.fillMaxWidth().padding(bottom = 16.h), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.r)
                .dropShadow(CircleShape, AlifShadows.Small)
                .clip(CircleShape)
                .background(AlifColors.White)
                .clickable(role = Role.Button) { onIntent(VoiceSetupIntent.Close) }
                .semantics { contentDescription = close },
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(Res.drawable.ic_close), contentDescription = null, tint = AlifColors.DeepLapis, modifier = Modifier.size(20.r))
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.alpha(AlifAlpha.DISABLED), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.w)) {
            Icon(painterResource(Res.drawable.ic_graphic_eq), contentDescription = null, tint = AlifColors.Slate, modifier = Modifier.size(16.r))
            Text(stringResource(Res.string.voice_setup_studio).uppercase(), style = MaterialTheme.typography.labelSmall, color = AlifColors.Slate)
        }
    }
}

// ---------------------------------------------------------------- night card

@Composable
private fun NightCard(state: VoiceSetupState, onIntent: (VoiceSetupIntent) -> Unit, cues: TeacherCues) {
    val shape = RoundedCornerShape(28.r)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(shape, AlifShadows.Hero)
            .clip(shape)
            .background(AlifBrushes.NightCard)
            .padding(20.r),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AvatarBuildStage(state, cues)
        Spacer(Modifier.height(28.h))
        CardTitles(state)
        Spacer(Modifier.height(16.h))
        Box(Modifier.fillMaxWidth().height(1.h).background(AlifColors.NightChip))
        Spacer(Modifier.height(12.h))
        CardFooter(state, onIntent)
    }
}

@Composable
private fun CardTitles(state: VoiceSetupState) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.h),
    ) {
        Text(stringResource(Res.string.voice_setup_eyebrow).uppercase(), style = MaterialTheme.typography.eyebrow, color = AlifColors.MistBlue)
        Text(state.title(), style = MaterialTheme.typography.headlineSmall, color = AlifColors.Parchment, textAlign = TextAlign.Center)
        Text(state.detail(), style = MaterialTheme.typography.bodyMedium, color = AlifColors.WhiteSoft, textAlign = TextAlign.Center)
    }
}

/** Connection chip on the left; Pause / Resume / Try again pill on the right. */
@Composable
private fun CardFooter(state: VoiceSetupState, onIntent: (VoiceSetupIntent) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier.clip(CircleShape).background(AlifColors.NightChip).padding(horizontal = 12.w, vertical = 4.h),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.w),
        ) {
            Icon(painterResource(state.connectionIcon()), contentDescription = null, tint = AlifColors.Gold, modifier = Modifier.size(14.r))
            Text(state.connectionText(), style = MaterialTheme.typography.labelMedium, color = AlifColors.Parchment)
        }
        Spacer(Modifier.weight(1f))
        state.cardAction()?.let { CardPill(it.label, onClick = { onIntent(it.intent) }) }
    }
}

@Composable
private fun CardPill(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = AlifColors.IvoryText,
        modifier = Modifier
            .clip(CircleShape)
            .background(AlifColors.NightPill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.w, vertical = 6.h),
    )
}

// ---------------------------------------------------------------- while you wait

@Composable
private fun WhileYouWait(state: VoiceSetupState) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.h)) {
        Text(
            text = stringResource(Res.string.voice_setup_while_you_wait).uppercase(),
            style = MaterialTheme.typography.eyebrowSmall,
            color = AlifColors.Slate,
            modifier = Modifier.padding(horizontal = 4.w),
        )
        if (state.showsPrivacyCard) PrivacyCard(state)
        DidYouKnowCard()
    }
}

/** Why the setup happens at all: the teacher listens on the phone, so the learner's voice stays on it. */
@Composable
private fun PrivacyCard(state: VoiceSetupState) {
    val shape = RoundedCornerShape(24.r)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(shape, AlifShadows.Soft)
            .clip(shape)
            .background(AlifColors.White)
            .padding(16.r),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.w),
    ) {
        Box(Modifier.size(56.r).clip(RoundedCornerShape(16.r)).background(AlifColors.Ivory), contentAlignment = Alignment.Center) {
            Icon(painterResource(Res.drawable.ic_lock), contentDescription = null, tint = AlifColors.MidnightLapis, modifier = Modifier.size(24.r))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.h)) {
            Text(stringResource(Res.string.voice_setup_privacy_title), style = MaterialTheme.typography.titleMedium.copy(fontFamily = AlifFonts.Heading), color = AlifColors.DeepLapis)
            Text(stringResource(Res.string.voice_setup_privacy_body, state.teacherName()), style = MaterialTheme.typography.bodySmall, color = AlifColors.Slate)
        }
    }
}

@Composable
private fun DidYouKnowCard() {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.r)).background(AlifBrushes.IvoryToStone).padding(14.r),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.w),
    ) {
        Box(Modifier.size(10.r).clip(CircleShape).background(AlifColors.Gold))
        Text(
            text = stringResource(Res.string.voice_setup_did_you_know),
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AlifFonts.Heading, fontStyle = FontStyle.Italic),
            color = AlifColors.DeepLapis,
        )
    }
}

// ---------------------------------------------------------------- actions

/** Main button, quiet button and the reassuring note under them; all depend on the phase. */
@Composable
private fun SetupActions(state: VoiceSetupState, onIntent: (VoiceSetupIntent) -> Unit) {
    val actions = state.actions()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        actions.primary?.let { AlifPrimaryButton(text = it.label, onClick = { onIntent(it.intent) }) }
        actions.secondary?.let { QuietButton(it.label, onClick = { onIntent(it.intent) }) }
        actions.note?.let {
            Text(it, style = MaterialTheme.typography.labelSmall, color = AlifColors.Slate, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.h))
        }
    }
}

@Composable
private fun QuietButton(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = AlifColors.DeepLapis,
        modifier = Modifier
            .padding(top = 10.h)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.w, vertical = 8.h),
    )
}

private fun VoiceSetupEffect.handle(onClose: () -> Unit, onOpenLesson: (String) -> Unit, cues: TeacherCues) = when (this) {
    VoiceSetupEffect.Closed -> onClose()
    is VoiceSetupEffect.OpenLesson -> onOpenLesson(glyph)
    is VoiceSetupEffect.CueTeacher -> cues.send(event)
}

@Preview
@Composable
private fun VoiceSetupDownloadingPreview() = AlifTheme {
    VoiceSetupScreen(
        state = VoiceSetupState(
            glyph = "ا", phase = VoiceSetupPhase.DOWNLOADING, stage = SetupStage.GATHERING,
            percent = 43, doneMb = 128, totalMb = 299, minutesLeft = 2, canLeaveApp = true, isVoiceCollectionOn = true,
        ),
        onIntent = {},
    )
}

@Preview
@Composable
private fun VoiceSetupKhurramOfflinePreview() = AlifTheme {
    VoiceSetupScreen(
        state = VoiceSetupState(glyph = "ا", teacher = Teacher.KHURRAM, phase = VoiceSetupPhase.FAILED, problem = VoiceSetupProblem.OFFLINE, percent = 20),
        onIntent = {},
    )
}
