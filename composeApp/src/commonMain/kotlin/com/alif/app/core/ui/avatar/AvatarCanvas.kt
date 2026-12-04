package com.alif.app.core.ui.avatar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws and animates one avatar with [controller]. The rig keeps its aspect ratio and is centred in
 * the space the modifier gives it. Tapping it fires the "avatarTapped" event.
 */
@Composable
fun AvatarCanvas(controller: AvatarController, modifier: Modifier = Modifier, tappable: Boolean = true) {
    val rig = controller.rig
    val paths = remember(rig) { rig.layers.map { layer -> layer.d?.toPath() } }
    val colors = remember(rig) { RigColors(rig) }
    var pose by remember(controller) { mutableStateOf(controller.update(0f)) }

    LaunchedEffect(controller) { controller.runFrames { pose = it } }

    val tapModifier = if (tappable) Modifier.pointerInput(controller) { detectAvatarTaps(controller) } else Modifier
    Canvas(modifier.then(tapModifier)) {
        val fit = fit(rig, size)
        withTransform({ translate(fit.dx, fit.dy); scale(fit.scale, fit.scale, Offset.Zero) }) {
            drawRig(rig, paths, colors, pose)
        }
    }
}

/** Advances the controller once per display frame, forever (cancelled with the composable). */
private suspend fun AvatarController.runFrames(onPose: (AvatarPose) -> Unit) {
    var last = withFrameNanos { it }
    while (true) {
        val now = withFrameNanos { it }
        onPose(update((now - last) / NANOS_PER_SECOND))
        last = now
    }
}

private suspend fun PointerInputScope.detectAvatarTaps(controller: AvatarController) =
    detectTapGestures { controller.tapAt(it, Size(size.width.toFloat(), size.height.toFloat())) }

private fun AvatarController.tapAt(offset: Offset, canvas: Size) {
    val fit = fit(rig, canvas)
    onTap((offset.x - fit.dx) / fit.scale, (offset.y - fit.dy) / fit.scale)
}

private class Fit(val scale: Float, val dx: Float, val dy: Float)

private fun fit(rig: AvatarRig, size: Size): Fit {
    val vw = rig.viewBox[0]
    val vh = rig.viewBox[1]
    val scale = min(size.width / vw, size.height / vh)
    return Fit(scale, (size.width - vw * scale) / 2f, (size.height - vh * scale) / 2f)
}

private fun String.toPath(): Path = PathParser().parsePathString(this).toPath()

// ---------------------------------------------------------------- drawing

/** Rig colours: a palette key or a #RRGGBB / #AARRGGBB hex, parsed once. */
private class RigColors(private val rig: AvatarRig) {
    private val cache = HashMap<String, Color>()
    operator fun get(key: String): Color = cache.getOrPut(key) { parseHex(if (key.startsWith("#")) key else rig.palette[key] ?: MISSING) }
}

private fun parseHex(hex: String): Color {
    val s = hex.removePrefix("#")
    val v = s.toLongOrNull(HEX_RADIX) ?: return Color.Magenta
    return when (s.length) {
        RGB_LENGTH -> Color(OPAQUE or v)
        ARGB_LENGTH -> Color(v)
        else -> Color.Magenta
    }
}

private fun DrawScope.bodyTransform(rig: AvatarRig, p: AvatarPose, block: DrawScope.() -> Unit) {
    val b = rig.pivots.getValue(GROUP_BODY)
    withTransform({
        translate(0f, p.bodyY)
        scale(1f, p.bodyScaleY, Offset(b[0], b[1]))
    }, block)
}

private fun DrawScope.headTransform(rig: AvatarRig, p: AvatarPose, block: DrawScope.() -> Unit) {
    val h = rig.pivots.getValue(GROUP_HEAD)
    bodyTransform(rig, p) {
        withTransform({
            translate(p.headX, p.headY)
            rotate(p.headRot, Offset(h[0], h[1]))
            scale(p.headScale, p.headScale, Offset(h[0], h[1]))
        }, block)
    }
}

private fun DrawScope.drawRig(rig: AvatarRig, paths: List<Path?>, c: RigColors, p: AvatarPose) {
    rig.layers.forEachIndexed { i, layer -> drawLayer(rig, layer, paths[i], c, p) }
    val gold = c[rig.sparkleColor]
    p.sparkles.forEach { drawPath(starPath(it.x, it.y, it.size), gold, alpha = it.alpha.coerceIn(0f, 1f)) }
}

private fun DrawScope.drawLayer(rig: AvatarRig, layer: RigLayer, path: Path?, c: RigColors, p: AvatarPose) {
    if (layer.type == LAYER_FACE) return headTransform(rig, p) { drawFace(rig, c, p) }
    if (path == null) return
    val draw: DrawScope.() -> Unit = { drawShape(layer, path, c) }
    if (layer.group == GROUP_HEAD) headTransform(rig, p, draw) else bodyTransform(rig, p, draw)
}

private fun DrawScope.drawShape(layer: RigLayer, path: Path, c: RigColors) {
    layer.fill?.let { drawPath(path, c[it], alpha = layer.opacity) }
    layer.stroke?.let { drawPath(path, c[it], alpha = layer.opacity, style = roundStroke(layer.strokeWidth)) }
}

private fun DrawScope.drawFace(rig: AvatarRig, c: RigColors, p: AvatarPose) {
    val fx = p.lookX * FACE_SHIFT_X
    val fy = p.lookY * FACE_SHIFT_Y
    drawBlush(rig.face.blush, c, p, fx, fy)
    drawEyes(rig.face.eyes, c, p, fx, fy)
    drawBrows(rig.face.brows, c, p, fx, fy)
    drawMouth(rig.face.mouth, c, p, fx, fy)
}

private fun DrawScope.drawBlush(b: BlushSpec?, c: RigColors, p: AvatarPose, fx: Float, fy: Float) {
    if (b == null || p.blush <= BLUSH_MIN) return
    for (pt in listOf(b.left, b.right)) {
        drawOval(
            c[b.color],
            topLeft = Offset(pt[0] + fx - b.rx, pt[1] + fy - b.ry),
            size = Size(b.rx * 2, b.ry * 2),
            alpha = BLUSH_ALPHA * p.blush,
        )
    }
}

private fun DrawScope.drawEyes(e: EyesSpec, c: RigColors, p: AvatarPose, fx: Float, fy: Float) {
    val open = (1 - p.blink) * (1 - SQUINT_CLOSE * p.squint)
    listOf(e.left, e.right).forEachIndexed { idx, pt ->
        val cx = pt[0] + fx + p.lookX * PUPIL_SHIFT_X
        val cy = pt[1] + fy + p.lookY * PUPIL_SHIFT_Y
        val ry = e.ry * max(open, MIN_EYE_OPEN)
        drawOval(c[e.color], topLeft = Offset(cx - e.rx, cy - ry), size = Size(e.rx * 2, ry * 2))
        if (open > HIGHLIGHT_MIN_OPEN) drawCircle(EyeHighlight, radius = e.rx * 0.28f, center = Offset(cx + e.rx * 0.3f, cy - ry * 0.35f))
        if (e.lid) drawLid(e, c, idx, cx, cy, ry)
    }
}

private fun DrawScope.drawLid(e: EyesSpec, c: RigColors, idx: Int, cx: Float, cy: Float, ry: Float) {
    val lid = Path().apply {
        moveTo(cx - e.rx * 1.15f, cy - ry * 0.2f)
        quadraticTo(cx, cy - ry * 1.25f - 2f, cx + e.rx * 1.15f, cy - ry * 0.2f)
    }
    drawPath(lid, c[e.color], style = roundStroke(LID_WIDTH))
    if (!e.lash) return
    val side = if (idx == 0) -1f else 1f
    drawLine(
        c[e.color],
        Offset(cx + side * e.rx * 1.1f, cy - ry * 0.35f),
        Offset(cx + side * e.rx * 1.4f, cy - ry * 0.6f),
        strokeWidth = LID_WIDTH,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawBrows(b: BrowsSpec, c: RigColors, p: AvatarPose, fx: Float, fy: Float) {
    for ((pt, s) in listOf(b.left to -1f, b.right to 1f)) {
        val base = pt[1] + fy - p.browRaise * BROW_RAISE
        val innerX = pt[0] + fx - s * b.width / 2f
        val outerX = pt[0] + fx + s * b.width / 2f
        val innerY = base - p.browWorry * BROW_WORRY_INNER
        val outerY = base + p.browWorry * BROW_WORRY_OUTER
        val brow = Path().apply {
            moveTo(outerX, outerY)
            quadraticTo(pt[0] + fx, min(innerY, outerY) - BROW_ARCH, innerX, innerY)
        }
        drawPath(brow, c[b.color], style = roundStroke(b.thickness))
    }
}

private fun DrawScope.drawMouth(m: MouthSpec, c: RigColors, p: AvatarPose, fx: Float, fy: Float) {
    val cx = m.center[0] + fx
    val cy = m.center[1] + fy
    val ww = m.width * (1 - 0.25f * p.open)
    val cornerY = cy - p.smile * 6f
    val topY = cy + p.smile * 2f - p.open * 6f
    val botY = cy + p.smile * 9f + p.open * 20f
    val mouth = Path().apply {
        moveTo(cx - ww / 2f, cornerY)
        quadraticTo(cx, topY, cx + ww / 2f, cornerY)
        quadraticTo(cx, botY, cx - ww / 2f, cornerY)
        close()
    }
    drawPath(mouth, c[if (p.open > MOUTH_OPEN_MIN) m.inner else m.color])
    drawPath(mouth, c[m.color], style = roundStroke(m.strokeWidth))
}

private fun roundStroke(width: Float) = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun starPath(x: Float, y: Float, r: Float) = Path().apply {
    for (i in 0 until STAR_POINTS) {
        val a = i * PI.toFloat() / (STAR_POINTS / 2) - PI.toFloat() / 2f
        val rr = if (i % 2 == 0) r else r * STAR_INNER
        val px = x + cos(a) * rr
        val py = y + sin(a) * rr
        if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}

private val EyeHighlight = Color.White.copy(alpha = 0.9f)

private const val NANOS_PER_SECOND = 1_000_000_000f
private const val MISSING = "#FF00FF"
private const val HEX_RADIX = 16
private const val RGB_LENGTH = 6
private const val ARGB_LENGTH = 8
private const val OPAQUE = 0xFF000000

private const val FACE_SHIFT_X = 3f
private const val FACE_SHIFT_Y = 2f
private const val PUPIL_SHIFT_X = 2.5f
private const val PUPIL_SHIFT_Y = 2f
private const val BLUSH_MIN = 0.01f
private const val BLUSH_ALPHA = 0.5f
private const val SQUINT_CLOSE = 0.45f
private const val MIN_EYE_OPEN = 0.08f
private const val HIGHLIGHT_MIN_OPEN = 0.35f
private const val LID_WIDTH = 2.5f
private const val BROW_RAISE = 6f
private const val BROW_WORRY_INNER = 7f
private const val BROW_WORRY_OUTER = 3f
private const val BROW_ARCH = 4f
private const val MOUTH_OPEN_MIN = 0.05f
private const val STAR_POINTS = 8
private const val STAR_INNER = 0.32f
