package com.alif.avatar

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
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun rememberAvatarController(rig: AvatarRig, behaviors: AvatarBehaviors): AvatarController =
    remember(rig) { AvatarController(rig, behaviors) }

/**
 * Draws and animates an avatar. Size it with the modifier; the rig keeps its aspect ratio
 * and is centred. Tapping the avatar fires the "avatarTapped" event.
 */
@Composable
fun AlifAvatar(controller: AvatarController, modifier: Modifier = Modifier, tappable: Boolean = true) {
    val rig = controller.rig
    val paths = remember(rig) { rig.layers.map { l -> l.d?.let { PathParser().parsePathString(it).toPath() } } }
    val colors = remember(rig) { RigColors(rig) }
    var pose by remember(controller) { mutableStateOf(controller.update(0f)) }

    LaunchedEffect(controller) {
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                pose = controller.update((now - last) / 1_000_000_000f)
                last = now
            }
        }
    }

    val tapModifier = if (!tappable) Modifier else Modifier.pointerInput(controller) {
        detectTapGestures { o ->
            val (k, dx, dy) = fit(rig, Size(size.width.toFloat(), size.height.toFloat()))
            controller.onTap((o.x - dx) / k, (o.y - dy) / k)
        }
    }

    Canvas(modifier.then(tapModifier)) {
        val (k, dx, dy) = fit(rig, size)
        withTransform({ translate(dx, dy); scale(k, k, Offset.Zero) }) {
            drawRig(rig, paths, colors, pose)
        }
    }
}

private fun fit(rig: AvatarRig, size: Size): Triple<Float, Float, Float> {
    val vw = rig.viewBox[0]; val vh = rig.viewBox[1]
    val scale = min(size.width / vw, size.height / vh)
    return Triple(scale, (size.width - vw * scale) / 2f, (size.height - vh * scale) / 2f)
}

// ---------------------------------------------------------------- drawing

private class RigColors(private val rig: AvatarRig) {
    private val cache = HashMap<String, Color>()
    operator fun get(key: String): Color = cache.getOrPut(key) { parseHex(if (key.startsWith("#")) key else rig.palette[key] ?: "#FF00FF") }
}

private fun parseHex(hex: String): Color {
    val s = hex.removePrefix("#")
    val v = s.toLong(16)
    return when (s.length) {
        6 -> Color(0xFF000000 or v)
        8 -> Color(v)          // AARRGGBB
        else -> Color.Magenta
    }
}

private fun DrawScope.bodyTransform(rig: AvatarRig, p: AvatarPose, block: DrawScope.() -> Unit) {
    val b = rig.pivots.getValue("body")
    withTransform({
        translate(0f, p.bodyY)
        scale(1f, p.bodyScaleY, Offset(b[0], b[1]))
    }, block)
}

private fun DrawScope.headTransform(rig: AvatarRig, p: AvatarPose, block: DrawScope.() -> Unit) {
    val h = rig.pivots.getValue("head")
    bodyTransform(rig, p) {
        withTransform({
            translate(p.headX, p.headY)
            rotate(p.headRot, Offset(h[0], h[1]))
            scale(p.headScale, p.headScale, Offset(h[0], h[1]))
        }, block)
    }
}

private fun DrawScope.drawRig(rig: AvatarRig, paths: List<Path?>, c: RigColors, p: AvatarPose) {
    rig.layers.forEachIndexed { i, layer ->
        if (layer.type == "face") { headTransform(rig, p) { drawFace(rig, c, p) }; return@forEachIndexed }
        val path = paths[i] ?: return@forEachIndexed
        val draw: DrawScope.() -> Unit = {
            layer.fill?.let { drawPath(path, c[it], alpha = layer.opacity) }
            layer.stroke?.let {
                drawPath(path, c[it], alpha = layer.opacity,
                    style = Stroke(layer.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        if (layer.group == "head") headTransform(rig, p, draw) else bodyTransform(rig, p, draw)
    }
    val gold = c[rig.sparkleColor]
    for (s in p.sparkles) drawPath(starPath(s.x, s.y, s.size), gold, alpha = s.alpha.coerceIn(0f, 1f))
}

@Suppress("DEPRECATION") // quadraticBezierTo is renamed quadraticTo in newer Compose; both work
private fun DrawScope.drawFace(rig: AvatarRig, c: RigColors, p: AvatarPose) {
    val f = rig.face
    val fx = p.lookX * 3f; val fy = p.lookY * 2f
    val round = Stroke(width = 1f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // blush
    f.blush?.let { b ->
        if (p.blush > 0.01f) for (pt in listOf(b.left, b.right)) {
            drawOval(c[b.color], topLeft = Offset(pt[0] + fx - b.rx, pt[1] + fy - b.ry),
                size = Size(b.rx * 2, b.ry * 2), alpha = 0.5f * p.blush)
        }
    }

    // eyes
    val e = f.eyes
    val open = (1 - p.blink) * (1 - 0.45f * p.squint)
    for ((idx, pt) in listOf(e.left, e.right).withIndex()) {
        val cx = pt[0] + fx + p.lookX * 2.5f
        val cy = pt[1] + fy + p.lookY * 2f
        val ry = e.ry * max(open, 0.08f)
        drawOval(c[e.color], topLeft = Offset(cx - e.rx, cy - ry), size = Size(e.rx * 2, ry * 2))
        if (open > 0.35f) drawCircle(Color.White.copy(alpha = 0.9f), radius = e.rx * 0.28f, center = Offset(cx + e.rx * 0.3f, cy - ry * 0.35f))
        if (e.lid) {
            val lid = Path().apply {
                moveTo(cx - e.rx * 1.15f, cy - ry * 0.2f)
                quadraticBezierTo(cx, cy - ry * 1.25f - 2f, cx + e.rx * 1.15f, cy - ry * 0.2f)
            }
            drawPath(lid, c[e.color], style = round.copyWidth(2.5f))
            if (e.lash) {
                val side = if (idx == 0) -1f else 1f
                drawLine(c[e.color], Offset(cx + side * e.rx * 1.1f, cy - ry * 0.35f),
                    Offset(cx + side * e.rx * 1.4f, cy - ry * 0.6f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            }
        }
    }

    // brows
    val b = f.brows
    for ((pt, s) in listOf(b.left to -1f, b.right to 1f)) {
        val base = pt[1] + fy - p.browRaise * 6f
        val innerX = pt[0] + fx - s * b.width / 2f
        val outerX = pt[0] + fx + s * b.width / 2f
        val innerY = base - p.browWorry * 7f
        val outerY = base + p.browWorry * 3f
        val brow = Path().apply {
            moveTo(outerX, outerY)
            quadraticBezierTo(pt[0] + fx, min(innerY, outerY) - 4f, innerX, innerY)
        }
        drawPath(brow, c[b.color], style = round.copyWidth(b.thickness))
    }

    // mouth
    val m = f.mouth
    val cx = m.center[0] + fx; val cy = m.center[1] + fy
    val ww = m.width * (1 - 0.25f * p.open)
    val cornerY = cy - p.smile * 6f
    val topY = cy + p.smile * 2f - p.open * 6f
    val botY = cy + p.smile * 9f + p.open * 20f
    val mouth = Path().apply {
        moveTo(cx - ww / 2f, cornerY)
        quadraticBezierTo(cx, topY, cx + ww / 2f, cornerY)
        quadraticBezierTo(cx, botY, cx - ww / 2f, cornerY)
        close()
    }
    drawPath(mouth, c[if (p.open > 0.05f) m.inner else m.color])
    drawPath(mouth, c[m.color], style = round.copyWidth(m.strokeWidth))
}

private fun Stroke.copyWidth(w: Float) = Stroke(width = w, cap = cap, join = join)

private fun starPath(x: Float, y: Float, r: Float) = Path().apply {
    for (i in 0 until 8) {
        val a = i * PI.toFloat() / 4f - PI.toFloat() / 2f
        val rr = if (i % 2 == 0) r else r * 0.32f
        val px = x + cos(a) * rr; val py = y + sin(a) * rr
        if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}
