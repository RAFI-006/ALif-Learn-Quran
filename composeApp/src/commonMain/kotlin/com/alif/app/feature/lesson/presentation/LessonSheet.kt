package com.alif.app.feature.lesson.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.cd_mic
import com.alif.app.resources.cd_write
import com.alif.app.resources.home_guide
import com.alif.app.resources.ic_check
import com.alif.app.resources.ic_edit
import com.alif.app.resources.ic_lock
import com.alif.app.resources.ic_mic
import com.alif.app.resources.lesson_completes_chapter
import com.alif.app.resources.lesson_continue_later
import com.alif.app.resources.lesson_handwriting
import com.alif.app.resources.lesson_mastery
import com.alif.app.resources.lesson_pronunciation
import com.alif.app.resources.lesson_skip_letter
import com.alif.app.resources.lesson_step_write
import com.alif.app.resources.lesson_tries
import com.alif.app.resources.lesson_tries_value
import com.alif.app.resources.lesson_unlocked_next
import com.alif.app.resources.lesson_unlocks_next
import com.alif.app.resources.percent_value
import com.alif.app.resources.result_again
import com.alif.app.resources.result_finish
import com.alif.app.resources.result_keep_practising
import com.alif.app.resources.result_mastered
import com.alif.app.resources.result_next
import com.alif.app.resources.score_none
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val PULSE_MS = 1400
private const val HALO_PULSE_SCALE = 1.18f
private const val HALO_VOICE_SCALE = 0.45f

/** The learner's half: ivory sheet with rounded top, step tabs, then the current step. */
@Composable
internal fun LessonSheet(
    state: LessonState,
    onIntent: (LessonIntent) -> Unit,
    writingSheet: @Composable () -> Unit,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(topStart = 32.r, topEnd = 32.r)
    Column(
        modifier = modifier
            .dropShadow(shape, AlifShadows.Sheet)
            .clip(shape)
            .background(AlifColors.Parchment)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .padding(start = 20.w, end = 20.w, top = 8.h, bottom = 12.h),
    ) {
        Box(Modifier.align(Alignment.CenterHorizontally).width(40.w).height(4.h).clip(CircleShape).background(AlifColors.Mist))
        Spacer(Modifier.height(8.h))
        StepTabs(state)
        Spacer(Modifier.height(10.h))
        AnimatedContent(
            targetState = state.step,
            transitionSpec = { (slideInVertically { it / AlifMotion.SLIDE_FRACTION } + fadeIn()) togetherWith fadeOut() },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { step ->
            when (step) {
                LessonStep.LISTEN, LessonStep.SAY -> SayPanel(state, onIntent)
                LessonStep.WRITE -> writingSheet()
                LessonStep.RESULT -> ResultPanel(state, onIntent)
            }
        }
    }
}

// ---------------------------------------------------------------- step tabs

@Composable
private fun StepTabs(state: LessonState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.w)) {
        state.steps.forEach { step -> StepTab(step, state, Modifier.weight(1f)) }
    }
}

@Composable
private fun StepTab(step: LessonStep, state: LessonState, modifier: Modifier) {
    val done = state.isDone(step)
    val active = step == state.step
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (active) AlifColors.MidnightLapis else if (done) AlifColors.PaleIndigo else AlifColors.StoneHigh)
            .padding(vertical = 6.h, horizontal = 6.w)
            .semantics(mergeDescendants = true) { },
        horizontalArrangement = Arrangement.spacedBy(4.w, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (active) Box(Modifier.size(6.r).clip(CircleShape).background(AlifColors.GoldPale))
        Text(
            text = stringResource(step.label),
            style = MaterialTheme.typography.labelMedium,
            color = if (active) AlifColors.GoldPale else if (done) AlifColors.Lapis else AlifColors.Graphite,
            maxLines = 1,
        )
        if (done) Icon(painterResource(Res.drawable.ic_check), contentDescription = null, tint = AlifColors.Lapis, modifier = Modifier.size(13.r))
        if (done && step == LessonStep.SAY) state.bestPronunciation?.let { ScoreBadge(it) }
    }
}

@Composable
private fun ScoreBadge(score: Int) {
    Text(
        text = stringResource(Res.string.percent_value, score),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = AlifColors.DeepLapis,
        modifier = Modifier.clip(CircleShape).background(AlifColors.GoldPale).padding(horizontal = 4.w),
    )
}

// ---------------------------------------------------------------- say

@Composable
private fun SayPanel(state: LessonState, onIntent: (LessonIntent) -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        LetterIdentity(state)
        SayControls(state, onIntent)
        MasteryCard(state)
    }
}

/** Big letter tile, its name and a hint for the sound. */
@Composable
private fun LetterIdentity(state: LessonState) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.w)) {
        Box(Modifier.size(64.r).clip(RoundedCornerShape(20.r)).background(AlifColors.PaleIndigoSoft), contentAlignment = Alignment.Center) {
            Text(state.letter.glyph, style = MaterialTheme.typography.arabicDisplay, color = AlifColors.DeepLapis)
        }
        Column(Modifier.weight(1f)) {
            Text(state.letter.name, style = MaterialTheme.typography.displayMedium, color = AlifColors.DeepLapis, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.w)) {
                Text(
                    text = state.letter.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = AlifColors.Slate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                AlifPill(stringResource(Res.string.home_guide), background = AlifColors.StoneHighest, contentColor = AlifColors.Graphite)
            }
        }
    }
}

/** Tries · mic · write, then the hint line (and the 3-tries way out). */
@Composable
private fun SayControls(state: LessonState, onIntent: (LessonIntent) -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.w), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TriesCircle(state)
            MicButton(state, onClick = { onIntent(LessonIntent.TapMic) })
            WriteCircle(state, onClick = { onIntent(LessonIntent.TapWrite) })
        }
        Spacer(Modifier.height(6.h))
        Text(state.sayHintText(), style = MaterialTheme.typography.labelMedium, color = AlifColors.Periwinkle, textAlign = TextAlign.Center)
        if (state.sayHint == SayHint.PREPARING && state.downloadPercent > 0) DownloadBar(state.downloadPercent)
        if (state.canContinueWithoutPass) ContinueLater(onClick = { onIntent(LessonIntent.ContinueAnyway) })
        if (state.canSkip) SkipLetter(onClick = { onIntent(LessonIntent.SkipLetter) })
    }
}

@Composable
private fun TriesCircle(state: LessonState) {
    Column(
        Modifier.size(52.r).clip(CircleShape).background(AlifColors.Stone).semantics(mergeDescendants = true) { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(Res.string.lesson_tries_value, state.tries, state.maxTries), style = MaterialTheme.typography.labelMedium, color = AlifColors.Periwinkle)
        Text(stringResource(Res.string.lesson_tries), style = MaterialTheme.typography.labelSmall, color = AlifColors.Graphite)
    }
}

/** The hero mic: gradient button in a pale halo that pulses, and swells with the learner's voice. */
@Composable
private fun MicButton(state: LessonState, onClick: () -> Unit) {
    val voice by animateFloatAsState(state.micLevel, tween(AlifMotion.QUICK_MS))
    val pulse by rememberInfiniteTransition().animateFloat(1f, HALO_PULSE_SCALE, infiniteRepeatable(tween(PULSE_MS, easing = LinearEasing), RepeatMode.Reverse))
    val haloScale = if (state.isListening) 1f + voice * HALO_VOICE_SCALE else if (state.isMicEnabled) pulse else 1f
    val label = stringResource(Res.string.cd_mic, state.letter.name)
    Box(Modifier.size(96.r), contentAlignment = Alignment.Center) {
        Box(Modifier.size(84.r).scale(haloScale).clip(CircleShape).background(AlifColors.MicHalo))
        Box(Modifier.size(80.r).clip(CircleShape).background(AlifColors.PaleIndigoStrong))
        Box(
            modifier = Modifier
                .size(72.r)
                .alpha(if (state.isMicEnabled || state.isListening) 1f else AlifAlpha.DISABLED)
                .dropShadow(CircleShape, AlifShadows.Button)
                .clip(CircleShape)
                .background(AlifBrushes.Mic)
                .clickable(enabled = state.isMicEnabled, role = Role.Button, onClick = onClick)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(Res.drawable.ic_mic), contentDescription = null, tint = AlifColors.GoldPale, modifier = Modifier.size(34.r))
            if (state.micStatus == MicStatus.SCORING) CircularProgressIndicator(Modifier.size(72.r), color = AlifColors.GoldPale, strokeWidth = 2.r)
        }
    }
}

@Composable
private fun WriteCircle(state: LessonState, onClick: () -> Unit) {
    val ring = if (state.isSayPassed) Modifier.border(2.r, AlifColors.GoldLight, CircleShape) else Modifier
    val label = stringResource(Res.string.cd_write)
    Column(
        modifier = Modifier
            .size(52.r)
            .alpha(if (state.canWrite) 1f else AlifAlpha.DISABLED)
            .then(ring)
            .clip(CircleShape)
            .background(if (state.canWrite) AlifColors.PaleIndigo else AlifColors.StoneHigh)
            .clickable(enabled = state.canWrite, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(painterResource(Res.drawable.ic_edit), contentDescription = null, tint = if (state.canWrite) AlifColors.Periwinkle else AlifColors.Graphite, modifier = Modifier.size(18.r))
        Text(stringResource(Res.string.lesson_step_write), style = MaterialTheme.typography.labelSmall, color = if (state.canWrite) AlifColors.DeepLapis else AlifColors.Graphite)
    }
}

@Composable
private fun DownloadBar(percent: Int) {
    LinearProgressIndicator(
        progress = { percent / PERCENT },
        color = AlifColors.Periwinkle,
        trackColor = AlifColors.StoneHigh,
        modifier = Modifier.padding(top = 6.h).width(160.w).height(3.h).clip(CircleShape),
    )
}

@Composable
private fun ContinueLater(onClick: () -> Unit) {
    Text(
        text = stringResource(Res.string.lesson_continue_later),
        style = MaterialTheme.typography.labelMedium,
        color = AlifColors.DeepLapis,
        modifier = Modifier
            .padding(top = 6.h)
            .clip(CircleShape)
            .background(AlifColors.PaleIndigoSoft)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.w, vertical = 6.h),
    )
}

/** Quiet way out: skip this letter for now (it comes back for review). */
@Composable
private fun SkipLetter(onClick: () -> Unit) {
    Text(
        text = stringResource(Res.string.lesson_skip_letter),
        style = MaterialTheme.typography.labelMedium,
        color = AlifColors.Graphite,
        modifier = Modifier
            .padding(top = 4.h)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.w, vertical = 6.h),
    )
}

private const val PERCENT = 100f

// ---------------------------------------------------------------- mastery

/** Mastery %, what it unlocks, the 80% tick and the two skill scores. */
@Composable
private fun MasteryCard(state: LessonState) {
    val shape = RoundedCornerShape(18.r)
    Column(
        Modifier.fillMaxWidth().dropShadow(shape, AlifShadows.Soft).clip(shape).background(AlifColors.White).padding(12.r),
        verticalArrangement = Arrangement.spacedBy(8.h),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.lesson_mastery, state.masteryPercent),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = AlifColors.DeepLapis,
                modifier = Modifier.weight(1f),
            )
            UnlockNote(state)
        }
        AlifMasteryBar(state.masteryFraction, state.unlockFraction, track = AlifColors.StoneHigh, fill = SolidColor(AlifColors.GoldLight))
        Row(horizontalArrangement = Arrangement.spacedBy(8.w)) {
            SkillChip(Res.string.lesson_pronunciation, state.bestPronunciation, Modifier.weight(1f))
            SkillChip(Res.string.lesson_handwriting, state.bestHandwriting, Modifier.weight(1f))
        }
    }
}

@Composable
private fun UnlockNote(state: LessonState) {
    val next = state.nextLetter
    val text = when {
        next == null -> stringResource(Res.string.lesson_completes_chapter, state.unlockThreshold)
        state.isMastered -> stringResource(Res.string.lesson_unlocked_next, next.name)
        else -> stringResource(Res.string.lesson_unlocks_next, state.unlockThreshold, next.name)
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.w)) {
        Icon(
            painter = painterResource(if (state.isMastered) Res.drawable.ic_check else Res.drawable.ic_lock),
            contentDescription = null,
            tint = if (state.isMastered) AlifColors.Bronze else AlifColors.Graphite,
            modifier = Modifier.size(12.r),
        )
        Text(text, style = MaterialTheme.typography.labelSmall, color = AlifColors.Slate, maxLines = 1)
    }
}

@Composable
private fun SkillChip(label: StringResource, score: Int?, modifier: Modifier) {
    Row(
        modifier.clip(CircleShape).background(AlifColors.Ivory).padding(horizontal = 10.w, vertical = 4.h).semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label), style = MaterialTheme.typography.labelSmall, color = AlifColors.Graphite, modifier = Modifier.weight(1f), maxLines = 1)
        Text(
            text = score?.let { stringResource(Res.string.percent_value, it) } ?: stringResource(Res.string.score_none),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (score != null) AlifColors.Charcoal else AlifColors.Graphite,
        )
    }
}

// ---------------------------------------------------------------- result

@Composable
private fun ResultPanel(state: LessonState, onIntent: (LessonIntent) -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.h)) {
        ResultHeader(state)
        MasteryCard(state)
        Spacer(Modifier.weight(1f))
        AlifPrimaryButton(
            text = stringResource(state.resultAction.label),
            onClick = { onIntent(state.resultAction.intent) },
            size = AlifButtonSize.Medium,
            arabicGlyph = state.nextLetter?.glyph?.takeIf { state.resultAction == ResultAction.NEXT_LETTER },
        )
        SecondaryAction(state, onIntent)
    }
}

@Composable
private fun ResultHeader(state: LessonState) {
    val title = if (state.isMastered) Res.string.result_mastered else Res.string.result_keep_practising
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.w)) {
        Box(Modifier.size(64.r).clip(RoundedCornerShape(20.r)).background(AlifBrushes.PrimaryDiagonal), contentAlignment = Alignment.Center) {
            Text(state.letter.glyph, style = MaterialTheme.typography.arabicDisplay, color = AlifColors.IvoryText)
        }
        Text(stringResource(title, state.letter.name), style = MaterialTheme.typography.headlineSmall, color = AlifColors.DeepLapis, modifier = Modifier.weight(1f))
    }
}

/** Practise again (after passing) or back to the chapter (when the letter still needs work). */
@Composable
private fun SecondaryAction(state: LessonState, onIntent: (LessonIntent) -> Unit) {
    val (text, intent) = if (state.canGoNext) Res.string.result_again to LessonIntent.PractiseAgain else Res.string.result_finish to LessonIntent.TapClose
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.labelMedium,
        color = AlifColors.Periwinkle,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().clip(CircleShape).clickable(role = Role.Button) { onIntent(intent) }.padding(vertical = 8.h),
    )
}

private val ResultAction.label: StringResource
    get() = when (this) {
        ResultAction.NEXT_LETTER -> Res.string.result_next
        ResultAction.FINISH_CHAPTER -> Res.string.result_finish
        ResultAction.PRACTISE_AGAIN -> Res.string.result_again
    }

private val ResultAction.intent: LessonIntent
    get() = when (this) {
        ResultAction.NEXT_LETTER, ResultAction.FINISH_CHAPTER -> LessonIntent.TapNext
        ResultAction.PRACTISE_AGAIN -> LessonIntent.PractiseAgain
    }
