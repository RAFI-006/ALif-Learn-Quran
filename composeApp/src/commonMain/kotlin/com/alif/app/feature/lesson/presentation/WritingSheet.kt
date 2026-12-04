package com.alif.app.feature.lesson.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alif.app.core.ui.components.*
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.theme.*
import com.alif.app.feature.lesson.domain.StrokePoint
import com.alif.app.resources.Res
import com.alif.app.resources.cd_close_writing
import com.alif.app.resources.cd_writing_canvas
import com.alif.app.resources.ic_close
import com.alif.app.resources.ic_delete
import com.alif.app.resources.ic_play_circle
import com.alif.app.resources.ic_undo
import com.alif.app.resources.write_check
import com.alif.app.resources.write_clear
import com.alif.app.resources.write_show_me
import com.alif.app.resources.write_subtitle
import com.alif.app.resources.write_title
import com.alif.app.resources.write_undo
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Pen width as a share of the canvas height. */
private const val PEN_SHARE = 0.045f
private val GuideRows = listOf(0.18f, 0.82f)
private const val BASELINE_ROW = 0.5f
private const val GUIDE_DASH = 8f

/** Writing step sheet: owns its own ViewModel and reports back to the lesson with [onLessonIntent]. */
@Composable
fun WritingSheetRoute(
    glyph: String,
    onLessonIntent: (LessonIntent) -> Unit,
    vm: WritingViewModel = koinViewModel { parametersOf(glyph) },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { onLessonIntent(it.toLessonIntent()) } }
    WritingSheet(state, vm::onIntent)
}

/** Stitch: ALIF - Letter 1 Lesson (Write Step) — header, tracing canvas, tools, check. */
@Composable
fun WritingSheet(state: WritingState, onIntent: (WritingIntent) -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.h)) {
        WritingHeader(state, onIntent)
        WritingCanvas(state, onIntent, Modifier.weight(1f).fillMaxWidth())
        WritingTools(state, onIntent)
        AlifPrimaryButton(
            text = stringResource(Res.string.write_check),
            onClick = { onIntent(WritingIntent.Check) },
            enabled = state.canCheck,
            size = AlifButtonSize.Medium,
        )
    }
}

@Composable
private fun WritingHeader(state: WritingState, onIntent: (WritingIntent) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.w)) {
                Text(stringResource(Res.string.write_title, state.letterName), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, color = AlifColors.DeepLapis)
                Text(state.glyph, style = MaterialTheme.typography.arabicCallout, color = AlifColors.DeepLapis)
            }
            Text(stringResource(Res.string.write_subtitle), style = MaterialTheme.typography.bodySmall, color = AlifColors.Slate)
        }
        val close = stringResource(Res.string.cd_close_writing)
        Box(
            Modifier.size(32.r).clip(CircleShape).background(AlifColors.Stone)
                .clickable(role = Role.Button) { onIntent(WritingIntent.Close) }
                .semantics { contentDescription = close },
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(Res.drawable.ic_close), contentDescription = null, tint = AlifColors.Graphite, modifier = Modifier.size(16.r))
        }
    }
}

/** White canvas with guide lines, the grey letter to trace and the learner's ink. */
@Composable
private fun WritingCanvas(state: WritingState, onIntent: (WritingIntent) -> Unit, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val arabic = AlifFonts.Arabic
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val ghost by animateColorAsState(if (state.isDemoing) AlifColors.MistBlue else AlifColors.StoneHighest, tween(AlifMotion.EMPHASIZED_MS))
    val layout = remember(canvasSize, state.glyph, arabic) { canvasSize.takeIf { it.height > 0 }?.let { glyphLayout(measurer, state.glyph, arabic, it.height.toFloat(), density) } }
    val description = stringResource(Res.string.cd_writing_canvas, state.letterName)
    val shape = RoundedCornerShape(22.r)

    LaunchedEffect(canvasSize, state.glyph) { sendGuide(canvasSize) { onIntent(WritingIntent.GuideReady(renderGlyphMask(measurer, state.glyph, arabic, it, density))) } }
    Canvas(
        modifier
            .clip(shape)
            .background(AlifColors.White)
            .border(1.r, AlifColors.StoneHighestSoft, shape)
            .onSizeChanged { canvasSize = it }
            .pointerInput(onIntent) { awaitEachGesture { trackStroke(size, onIntent) } }
            .semantics { contentDescription = description },
    ) {
        drawGuideLines()
        layout?.let { drawGlyph(it, ghost) }
        drawStrokes(state.strokes, AlifColors.MidnightLapis, size.height * PEN_SHARE)
    }
}

/** Measures the guide once the canvas has a size. */
private fun sendGuide(size: IntSize, send: (IntSize) -> Unit) {
    if (size.width > 0 && size.height > 0) send(size)
}

/** One finger-down → finger-up is one stroke; a tap is a dot (the dots of ب, ت, ث…). */
private suspend fun AwaitPointerEventScope.trackStroke(canvas: IntSize, onIntent: (WritingIntent) -> Unit) {
    val down = awaitFirstDown()
    onIntent(WritingIntent.StartStroke(down.position.toStrokePoint(canvas)))
    drag(down.id) { it.extendStroke(canvas, onIntent) }
}

private fun PointerInputChange.extendStroke(canvas: IntSize, onIntent: (WritingIntent) -> Unit) {
    onIntent(WritingIntent.ExtendStroke(position.toStrokePoint(canvas)))
    consume()
}

private fun Offset.toStrokePoint(canvas: IntSize) = StrokePoint(x / canvas.width, y / canvas.height)

private fun DrawScope.drawGuideLines() {
    val dashed = PathEffect.dashPathEffect(floatArrayOf(GUIDE_DASH, GUIDE_DASH))
    GuideRows.forEach { row -> drawLine(AlifColors.Mist, Offset(0f, size.height * row), Offset(size.width, size.height * row), pathEffect = dashed) }
    drawLine(AlifColors.PaleIndigo, Offset(0f, size.height * BASELINE_ROW), Offset(size.width, size.height * BASELINE_ROW))
}

private fun DrawScope.drawStrokes(strokes: List<List<StrokePoint>>, ink: Color, width: Float) {
    strokes.filter { it.isNotEmpty() }.forEach { stroke -> drawStroke(stroke, ink, width) }
}

private fun DrawScope.drawStroke(stroke: List<StrokePoint>, ink: Color, width: Float) {
    val points = stroke.map { Offset(it.x * size.width, it.y * size.height) }
    if (points.size == 1) return drawCircle(ink, radius = width / 2f, center = points.first())
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        points.drop(1).forEach { lineTo(it.x, it.y) }
    }
    drawPath(path, ink, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** Undo · Clear on the left, "Show me" on the right. */
@Composable
private fun WritingTools(state: WritingState, onIntent: (WritingIntent) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.w), verticalAlignment = Alignment.CenterVertically) {
        ToolPill(Res.drawable.ic_undo, stringResource(Res.string.write_undo), enabled = state.canUndo) { onIntent(WritingIntent.Undo) }
        ToolPill(Res.drawable.ic_delete, stringResource(Res.string.write_clear), enabled = state.canUndo) { onIntent(WritingIntent.Clear) }
        Spacer(Modifier.weight(1f))
        ToolPill(Res.drawable.ic_play_circle, stringResource(Res.string.write_show_me), highlighted = true) { onIntent(WritingIntent.ShowMe) }
    }
}

@Composable
private fun ToolPill(icon: DrawableResource, text: String, enabled: Boolean = true, highlighted: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(32.h)
            .alpha(if (enabled) 1f else AlifAlpha.DISABLED)
            .clip(CircleShape)
            .background(if (highlighted) AlifColors.PaleIndigoSoft else AlifColors.Stone)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.w),
        horizontalArrangement = Arrangement.spacedBy(4.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = if (highlighted) AlifColors.Periwinkle else AlifColors.Graphite, modifier = Modifier.size(15.r))
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (highlighted) AlifColors.DeepLapis else AlifColors.Slate)
    }
}

private fun WritingEffect.toLessonIntent(): LessonIntent = when (this) {
    is WritingEffect.Checked -> LessonIntent.WritingChecked(score)
    WritingEffect.DemoStarted -> LessonIntent.WritingDemoStarted
    WritingEffect.Closed -> LessonIntent.CloseWriting
}

@Preview
@Composable
private fun WritingSheetPreview() = AlifTheme {
    Box(Modifier.background(AlifColors.Parchment).padding(20.r).height(380.h)) {
        WritingSheet(WritingState(glyph = "ب", letterName = "Baa", strokes = listOf(listOf(StrokePoint(0.3f, 0.5f), StrokePoint(0.7f, 0.52f)))), onIntent = {})
    }
}
