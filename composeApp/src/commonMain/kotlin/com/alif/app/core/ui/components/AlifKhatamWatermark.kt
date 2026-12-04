package com.alif.app.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import com.alif.app.core.ui.theme.AlifAlpha

/**
 * Faint eight-point star (khatam) used as a corner watermark.
 * Drawn on the 200-unit grid of the Stitch SVG, so it stays crisp at any size; the whole drawing is
 * faded as one layer ([alpha], 5–8% per the brief).
 */
@Composable
fun AlifKhatamWatermark(
    color: Color,
    modifier: Modifier = Modifier,
    alpha: Float = AlifAlpha.WATERMARK,
    strokeWidth: Float = Khatam.STROKE,
) {
    Canvas(modifier.graphicsLayer { this.alpha = alpha }) { drawKhatam(color, strokeWidth) }
}

// Geometry of the Stitch watermark, in units of its 200 × 200 view box.
internal object Khatam {
    const val GRID = 200f
    const val SQUARE = 130f
    const val SQUARE_CORNER = 4f
    const val INNER_RING = 46f
    const val OUTER_RING = 68f
    const val CROSS_REACH = 88f
    const val DIAGONAL_REACH = 62f
    const val STROKE = 1.5f
    const val FINE_STROKE = 0.75f
    const val DASH = 3f
    const val STAR_TURN = 45f
}

private fun DrawScope.drawKhatam(color: Color, strokeWidth: Float) {
    val unit = size.minDimension / Khatam.GRID
    val stroke = Stroke(width = strokeWidth * unit)
    val dashed = Stroke(
        width = strokeWidth * unit,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(Khatam.DASH * unit, Khatam.DASH * unit)),
    )
    drawStarSquares(color, unit, stroke)
    drawCircle(color, radius = Khatam.INNER_RING * unit, style = stroke)
    drawCircle(color, radius = Khatam.OUTER_RING * unit, style = dashed)
    drawRays(color, unit)
}

private fun DrawScope.drawStarSquares(color: Color, unit: Float, stroke: Stroke) {
    val side = Khatam.SQUARE * unit
    val topLeft = center - Offset(side / 2, side / 2)
    val corner = CornerRadius(Khatam.SQUARE_CORNER * unit)
    drawRoundRect(color, topLeft, Size(side, side), corner, style = stroke)
    rotate(Khatam.STAR_TURN) { drawRoundRect(color, topLeft, Size(side, side), corner, style = stroke) }
}

private fun DrawScope.drawRays(color: Color, unit: Float) {
    val width = Khatam.FINE_STROKE * unit
    val cross = Khatam.CROSS_REACH * unit
    val diagonal = Khatam.DIAGONAL_REACH * unit
    drawLine(color, center - Offset(0f, cross), center + Offset(0f, cross), width)
    drawLine(color, center - Offset(cross, 0f), center + Offset(cross, 0f), width)
    drawLine(color, center - Offset(diagonal, diagonal), center + Offset(diagonal, diagonal), width)
    drawLine(color, center + Offset(-diagonal, diagonal), center + Offset(diagonal, -diagonal), width)
}
