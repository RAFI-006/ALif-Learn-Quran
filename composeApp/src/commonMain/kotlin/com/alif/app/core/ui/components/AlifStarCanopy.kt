package com.alif.app.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import com.alif.app.core.ui.theme.AlifAlpha
import com.alif.app.core.ui.theme.AlifColors

/**
 * Large star pattern at the top of the sign-in sky, fading out like starlight.
 * Geometry from the Stitch SVG (200-unit view box); drawn square, sized by the caller.
 */
@Composable
fun AlifStarCanopy(color: Color, modifier: Modifier = Modifier, alpha: Float = AlifAlpha.WATERMARK) {
    val star = remember { PathParser().parsePathString(SIXTEEN_POINT_STAR).toPath() }
    Canvas(
        modifier.graphicsLayer {
            this.alpha = alpha
            compositingStrategy = CompositingStrategy.Offscreen
        },
    ) {
        drawCanopy(star, color)
        drawRect(CanopyFade, blendMode = BlendMode.DstIn)
    }
}

private const val SIXTEEN_POINT_STAR =
    "M100 0 L120 40 L165 35 L160 80 L200 100 L160 120 L165 165 L120 160 L100 200 L80 160 L35 165 L40 120 L0 100 L40 80 L35 35 L80 40 Z"

private object Canopy {
    const val GRID = 200f
    const val STROKE = 0.75f
    const val OUTER_SQUARE = 140f
    const val INNER_SQUARE = 84f
    const val RING_LARGE = 70f
    const val RING_MEDIUM = 45f
    const val RING_SMALL = 22f
    const val RAY_REACH = 78f
    const val DIAGONAL_REACH = 55f
    const val TURN = 45f
    const val FADE_CENTER_Y = 0.4f
    const val FADE_MID_STOP = 0.6f
    const val FADE_MID_ALPHA = 0.6f
}

/** Radial mask: fully visible near the upper middle, gone at the edges (SVG radialGradient 50% 40%). */
private object CanopyFade : ShaderBrush() {
    override fun createShader(size: Size): Shader = RadialGradientShader(
        center = Offset(size.width / 2, size.height * Canopy.FADE_CENTER_Y),
        radius = size.minDimension / 2,
        colors = listOf(AlifColors.White, AlifColors.White.copy(alpha = Canopy.FADE_MID_ALPHA), AlifColors.Transparent),
        colorStops = listOf(0f, Canopy.FADE_MID_STOP, 1f),
    )
}

private fun DrawScope.drawCanopy(star: Path, color: Color) {
    val unit = size.minDimension / Canopy.GRID
    withTransform({ scale(unit, unit, pivot = Offset.Zero) }) {
        drawPath(star, color, style = Stroke(Canopy.STROKE))
    }
    val stroke = Stroke(Canopy.STROKE * unit)
    drawTurnedSquare(color, Canopy.OUTER_SQUARE * unit, stroke)
    drawTurnedSquare(color, Canopy.INNER_SQUARE * unit, stroke)
    drawCircle(color, radius = Canopy.RING_LARGE * unit, style = stroke)
    drawCircle(color, radius = Canopy.RING_MEDIUM * unit, style = stroke)
    drawCircle(color, radius = Canopy.RING_SMALL * unit, style = stroke)
    drawCanopyRays(color, unit)
}

private fun DrawScope.drawTurnedSquare(color: Color, side: Float, stroke: Stroke) {
    val topLeft = center - Offset(side / 2, side / 2)
    drawRect(color, topLeft, Size(side, side), style = stroke)
    rotate(Canopy.TURN) { drawRect(color, topLeft, Size(side, side), style = stroke) }
}

private fun DrawScope.drawCanopyRays(color: Color, unit: Float) {
    val width = Canopy.STROKE * unit
    val reach = Canopy.RAY_REACH * unit
    val diagonal = Canopy.DIAGONAL_REACH * unit
    drawLine(color, center - Offset(0f, reach), center + Offset(0f, reach), width)
    drawLine(color, center - Offset(reach, 0f), center + Offset(reach, 0f), width)
    drawLine(color, center - Offset(diagonal, diagonal), center + Offset(diagonal, diagonal), width)
    drawLine(color, center + Offset(-diagonal, diagonal), center + Offset(diagonal, -diagonal), width)
}
