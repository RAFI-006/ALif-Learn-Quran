package com.alif.app.feature.lesson.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.ui.avatar.TeacherCues
import com.alif.app.core.ui.avatar.rememberTeacherCues
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.system.AlifSystemBarsEffect
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.cd_captions
import com.alif.app.resources.cd_close_lesson
import com.alif.app.resources.cd_lesson_progress
import com.alif.app.resources.ic_close
import com.alif.app.resources.ic_closed_caption
import com.alif.app.resources.letter_of_total
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Top half = 50% of the screen plus the strip the sheet's rounded top overlaps. */
private const val TEACHER_FRACTION = 0.52f
private const val SHEET_FRACTION = 0.5f

/** Stitch arch: 184 × 216. */
private const val ARCH_RATIO = 184f / 216f

@Composable
fun LessonRoute(
    glyph: String,
    onClose: () -> Unit,
    onNext: (String?) -> Unit,
    onOpenMicAccess: (String) -> Unit,
    onOpenVoiceSetup: (String) -> Unit,
    vm: LessonViewModel = koinViewModel { parametersOf(glyph) },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val cues = rememberTeacherCues()
    LaunchedEffect(Unit) { vm.effects.collect { it.handle(onClose, onNext, onOpenMicAccess, onOpenVoiceSetup, cues) } }
    LifecycleResumeEffect(Unit) {
        vm.onIntent(LessonIntent.ReturnToLesson)
        onPauseOrDispose { }
    }
    LessonScreen(
        state = state,
        onIntent = vm::onIntent,
        teacherCues = cues,
        writingSheet = { WritingSheetRoute(glyph, onLessonIntent = vm::onIntent) },
    )
}

/**
 * Lesson (Stitch: ALIF - Letter 1 Lesson): strict 50/50 split. The teacher stays on top the whole
 * time; the learner's sheet below switches between Say, Write and Result.
 */
@Composable
fun LessonScreen(
    state: LessonState,
    onIntent: (LessonIntent) -> Unit,
    teacherCues: TeacherCues = rememberTeacherCues(),
    writingSheet: @Composable () -> Unit = {},
) {
    AlifSystemBarsEffect(lightIcons = true)
    AlifScreen(background = AlifBrushes.Night) {
        TeacherStage(state, onIntent, teacherCues, Modifier.fillMaxWidth().fillMaxHeight(TEACHER_FRACTION))
        LessonSheet(state, onIntent, writingSheet, Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(SHEET_FRACTION))
    }
}

// ---------------------------------------------------------------- teacher (top half)

@Composable
private fun TeacherStage(state: LessonState, onIntent: (LessonIntent) -> Unit, cues: TeacherCues, modifier: Modifier) {
    Box(modifier.clipToBounds()) {
        AlifKhatamWatermark(color = AlifColors.PaleIndigo, modifier = Modifier.align(Alignment.Center).size(420.r))
        Box(Modifier.align(Alignment.Center).size(288.r).background(AlifBrushes.GoldHalo))
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(start = 20.w, end = 20.w, top = 4.h, bottom = 32.h),
        ) {
            LessonHeader(state, onIntent)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                TeacherArch(state, cues, Modifier.align(Alignment.TopCenter).padding(top = 8.h, bottom = 44.h))
                if (state.showCaptions) CaptionCard(state, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

/** Close · "LETTER 1 OF 28" with step segments · captions on/off. */
@Composable
private fun LessonHeader(state: LessonState, onIntent: (LessonIntent) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        GlassButton(Res.drawable.ic_close, stringResource(Res.string.cd_close_lesson), onClick = { onIntent(LessonIntent.TapClose) })
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.h)) {
            Text(
                text = stringResource(Res.string.letter_of_total, state.letter.order, state.letterCount),
                style = MaterialTheme.typography.eyebrowSmall,
                color = AlifColors.GoldPale,
            )
            StepSegments(state)
        }
        GlassButton(
            icon = Res.drawable.ic_closed_caption,
            description = stringResource(Res.string.cd_captions),
            onClick = { onIntent(LessonIntent.ToggleCaptions) },
            isOn = state.showCaptions,
        )
    }
}

@Composable
private fun StepSegments(state: LessonState) {
    val description = stringResource(Res.string.cd_lesson_progress, state.stepNumber, state.steps.size)
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = description
            progressBarRangeInfo = ProgressBarRangeInfo(state.stepNumber.toFloat(), 0f..state.steps.size.toFloat())
        },
        horizontalArrangement = Arrangement.spacedBy(6.w),
    ) {
        state.steps.forEachIndexed { index, _ ->
            val reached = index < state.stepNumber
            Box(Modifier.width(28.w).height(4.h).clip(CircleShape).background(if (reached) AlifColors.GoldPale else AlifColors.SkyIndigoFaint))
        }
    }
}

/** Round translucent button on the night sky (close, captions). */
@Composable
private fun GlassButton(icon: DrawableResource, description: String, onClick: () -> Unit, isOn: Boolean = true) {
    Box(
        modifier = Modifier
            .size(40.r)
            .clip(CircleShape)
            .background(AlifColors.NightGlass)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = AlifColors.IvoryText,
            modifier = Modifier.size(20.r).alpha(if (isOn) 1f else AlifAlpha.DISABLED),
        )
    }
}

/** The animated teacher framed in a mihrab arch with a gold rim fading towards the foot. */
@Composable
private fun TeacherArch(state: LessonState, cues: TeacherCues, modifier: Modifier) {
    val shape = RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 8, bottomEndPercent = 8)
    Box(
        modifier
            .fillMaxHeight()
            .aspectRatio(ARCH_RATIO, matchHeightConstraintsFirst = true)
            .dropShadow(shape, AlifShadows.Night)
            .clip(shape)
            .background(AlifBrushes.ArchRim)
            .padding(1.5.r),
    ) {
        Box(Modifier.fillMaxSize().clip(shape).background(AlifColors.MidnightLapis)) {
            AlifAnimatedTeacher(
                teacher = state.teacher,
                cues = cues,
                attention = state.micLevel,
                modifier = Modifier.fillMaxSize().padding(top = 10.h),
            )
            Box(Modifier.matchParentSize().background(AlifBrushes.ArchVignette))
        }
    }
}

/** Noor's words as text (no voice yet), overlapping the foot of the arch. */
@Composable
private fun CaptionCard(state: LessonState, modifier: Modifier) {
    val shape = RoundedCornerShape(16.r)
    Column(
        modifier = modifier
            .widthIn(max = 342.w)
            .fillMaxWidth()
            .dropShadow(shape, AlifShadows.Night)
            .clip(shape)
            .background(AlifColors.CaptionGlass)
            .padding(horizontal = 16.w, vertical = 12.h)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.w)) {
            Box(Modifier.size(6.r).clip(CircleShape).background(AlifColors.GoldLight))
            Text(stringResource(state.teacher.displayName).uppercase(), style = MaterialTheme.typography.eyebrowSmall, color = AlifColors.PaleIndigo)
        }
        Spacer(Modifier.height(4.h))
        Crossfade(targetState = state.noorLine) { line ->
            Text(line.text(), style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic, fontFamily = AlifFonts.Heading), color = AlifColors.IvoryText)
        }
    }
}

private fun LessonEffect.handle(
    onClose: () -> Unit,
    onNext: (String?) -> Unit,
    onOpenMicAccess: (String) -> Unit,
    onOpenVoiceSetup: (String) -> Unit,
    cues: TeacherCues,
) = when (this) {
    LessonEffect.Close -> onClose()
    is LessonEffect.GoToNextLetter -> onNext(glyph)
    is LessonEffect.OpenMicAccess -> onOpenMicAccess(glyph)
    is LessonEffect.OpenVoiceSetup -> onOpenVoiceSetup(glyph)
    is LessonEffect.CueTeacher -> cues.send(event)
}

@Preview
@Composable
private fun LessonScreenSayPreview() = AlifTheme {
    val letter = Alphabet.letters.first()
    LessonScreen(
        state = LessonState(letter = letter, nextLetter = Alphabet.next(letter.glyph), micStatus = MicStatus.IDLE, tries = 1, lastScore = 72, bestPronunciation = 72),
        onIntent = {},
    )
}
