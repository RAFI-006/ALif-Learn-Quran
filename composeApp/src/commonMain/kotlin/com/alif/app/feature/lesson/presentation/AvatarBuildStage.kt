package com.alif.app.feature.lesson.presentation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import com.alif.app.core.ui.avatar.TeacherCues
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.percent_value
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/** The not-yet-built part of the avatar: a faint blueprint silhouette. */
private const val GHOST_ALPHA = 0.28f

/** Gold motes drifting up through the arch while it builds. */
private const val MOTE_COUNT = 16
private const val MOTE_CYCLE_MS = 6_000
private const val MOTE_SPEEDS = 2
private const val MOTE_MARGIN = 0.12f
private const val MOTE_MAX_ALPHA = 0.85f
private const val MOTE_WOBBLE_FRACTION = 0.04f

/** Spreads motes evenly without a random generator (golden-ratio and two other irrational steps). */
private const val GOLDEN_STEP = 0.618034f
private const val PHASE_STEP = 0.414214f
private const val SIZE_STEP = 0.732051f

/** The build line shimmers a few times per mote cycle. */
private const val SHIMMER_PULSES = 3
private const val SHIMMER_MIN_ALPHA = 0.55f
private const val TWO_PI = (2 * PI).toFloat()
private const val QUARTER_TURN = 90f
private const val HALF_TURN = 180f
private const val FINIAL_DEGREES = 45f

private val GhostPaint = Paint().apply {
    alpha = GHOST_ALPHA
    colorFilter = ColorFilter.tint(AlifColors.MistBlue, BlendMode.SrcIn)
}

/**
 * The teacher being "built" in the mihrab arch while the download runs: below the gold build line she is
 * drawn in full colour, above it only as a blueprint silhouette. The line rises with the progress, gold
 * motes drift up, and the arch rim is traced in gold from both feet towards the top. She breathes and
 * blinks the whole time and greets the learner (via [cues]) once she is complete.
 */
@Composable
internal fun AvatarBuildStage(state: VoiceSetupState, cues: TeacherCues, modifier: Modifier = Modifier) {
    val built = animateFloatAsState(state.progress, tween(AlifMotion.EMPHASIZED_MS))
    val percent = stringResource(Res.string.percent_value, state.percent)
    Box(
        modifier = modifier.semantics {
            contentDescription = percent
            progressBarRangeInfo = ProgressBarRangeInfo(state.progress, 0f..1f)
        },
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(Modifier.padding(top = 6.h).size(width = 176.w, height = 208.h)) {
            BuildingArch(state, cues, built)
            ArchTrace(built, Modifier.fillMaxSize())
            PercentChip(percent, Modifier.align(Alignment.BottomCenter).offset(y = 12.h))
        }
        Finial()
    }
}

@Composable
private fun BuildingArch(state: VoiceSetupState, cues: TeacherCues, built: State<Float>) {
    val arch = RoundedCornerShape(topStartPercent = 50, topEndPercent = 50)
    Box(Modifier.fillMaxSize().clip(arch).background(AlifColors.WhiteVeil)) {
        Box(Modifier.fillMaxSize().padding(top = 16.h, bottom = 18.h)) {
            AlifAnimatedTeacher(teacher = state.teacher, cues = cues, modifier = Modifier.fillMaxSize().revealBuilt(built))
            if (state.isInProgress) BuildEffects(built, Modifier.fillMaxSize())
        }
    }
}

/** Draws the avatar twice: as a blueprint above the build line and in full colour below it. */
private fun Modifier.revealBuilt(built: State<Float>): Modifier = drawWithContent {
    val buildLine = size.height * (1f - built.value)
    clipRect(bottom = buildLine) {
        drawIntoCanvas { it.saveLayer(size.toRect(), GhostPaint) }
        this@drawWithContent.drawContent()
        drawIntoCanvas { it.restore() }
    }
    clipRect(top = buildLine) { this@drawWithContent.drawContent() }
}

/** The shimmering build line and the rising motes; only composed (and animated) while building. */
@Composable
private fun BuildEffects(built: State<Float>, modifier: Modifier) {
    val time = rememberInfiniteTransition().animateFloat(0f, 1f, infiniteRepeatable(tween(MOTE_CYCLE_MS, easing = LinearEasing)))
    val line = 1.5.r
    val glow = 28.h
    val mote = 2.r
    Canvas(modifier) {
        drawMotes(time.value, mote.toPx())
        drawBuildLine(built.value, time.value, line.toPx(), glow.toPx())
    }
}

private fun DrawScope.drawBuildLine(built: Float, time: Float, line: Float, glow: Float) {
    val y = size.height * (1f - built)
    val shimmer = SHIMMER_MIN_ALPHA + (1f - SHIMMER_MIN_ALPHA) * (sin(time * TWO_PI * SHIMMER_PULSES) + 1f) / 2f
    drawRect(
        brush = Brush.verticalGradient(listOf(AlifColors.Transparent, AlifColors.GoldGlow), startY = y - glow, endY = y),
        topLeft = Offset(0f, y - glow),
        size = Size(size.width, glow),
    )
    drawLine(
        brush = Brush.horizontalGradient(listOf(AlifColors.Transparent, AlifColors.GoldLight, AlifColors.Transparent)),
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = line,
        alpha = shimmer,
    )
}

/** Each mote loops bottom → top at a whole-number speed, so the loop has no visible jump. */
private fun DrawScope.drawMotes(time: Float, radius: Float) {
    repeat(MOTE_COUNT) { i ->
        val speed = 1 + i % MOTE_SPEEDS
        val t = fraction(time * speed + fraction(i * PHASE_STEP))
        val wobble = sin((t + i * GOLDEN_STEP) * TWO_PI) * size.width * MOTE_WOBBLE_FRACTION
        val x = size.width * (MOTE_MARGIN + fraction(i * GOLDEN_STEP) * (1f - 2 * MOTE_MARGIN)) + wobble
        val alpha = sin(t * PI.toFloat()) * MOTE_MAX_ALPHA
        drawCircle(AlifColors.GoldLight, radius * (1f + fraction(i * SIZE_STEP)), Offset(x, size.height * (1f - t)), alpha = alpha)
    }
}

private fun fraction(value: Float): Float = value - floor(value)

/** The arch rim: a faint track, traced in gold from both feet up to the top as the download grows. */
@Composable
private fun ArchTrace(built: State<Float>, modifier: Modifier) {
    val stroke = 2.r
    Canvas(modifier) {
        val width = stroke.toPx()
        val sides = listOf(archSide(width / 2, isLeft = true), archSide(width / 2, isLeft = false))
        sides.forEach { drawPath(it, AlifColors.RingTrack, style = Stroke(width)) }
        sides.forEach { drawPath(it.firstPart(built.value), AlifColors.Gold, style = Stroke(width, cap = StrokeCap.Round)) }
    }
}

/** One half of the arch outline, from its foot up the side and over the curve to the top centre. */
private fun DrawScope.archSide(inset: Float, isLeft: Boolean): Path {
    val x = if (isLeft) inset else size.width - inset
    val curve = Rect(inset, inset, size.width - inset, size.width - inset)
    return Path().apply {
        moveTo(x, size.height)
        lineTo(x, size.width / 2)
        arcTo(curve, if (isLeft) HALF_TURN else 0f, if (isLeft) QUARTER_TURN else -QUARTER_TURN, forceMoveTo = false)
    }
}

private fun Path.firstPart(fraction: Float): Path {
    val measure = PathMeasure().apply { setPath(this@firstPart, false) }
    return Path().also { measure.getSegment(0f, measure.length * fraction, it, true) }
}

@Composable
private fun PercentChip(text: String, modifier: Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = AlifColors.Parchment,
        modifier = modifier.clip(CircleShape).background(AlifColors.NightMid).padding(horizontal = 12.w, vertical = 3.h),
    )
}

/** The gold diamond on top of the arch. */
@Composable
private fun Finial() {
    Box(Modifier.size(12.r).rotate(FINIAL_DEGREES).background(AlifColors.GoldFinial), contentAlignment = Alignment.Center) {
        Box(Modifier.size(6.r).background(AlifColors.Gold))
    }
}
