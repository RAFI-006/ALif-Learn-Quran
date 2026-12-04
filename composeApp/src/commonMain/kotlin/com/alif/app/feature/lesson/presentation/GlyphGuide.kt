package com.alif.app.feature.lesson.presentation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.alif.app.feature.lesson.domain.GlyphMask
import com.alif.app.feature.lesson.domain.HandwritingRules
import kotlin.math.max
import kotlin.math.roundToInt

/*
 * The grey guide letter on the writing canvas, and the same letter rendered small as a GlyphMask for
 * the tracing check. Both use one layout rule (font size = a share of the height, centred), so the
 * mask lines up with what the learner sees at any canvas size.
 */

/** Font size as a share of the canvas height. Amiri's line box is taller than the glyph; above ~0.75 tall letters get clipped. */
private const val GLYPH_HEIGHT_SHARE = 0.7f

/** Pixels at least this opaque count as ink (0..255). */
private const val INK_ALPHA = 64
private const val ALPHA_SHIFT = 24

internal fun glyphLayout(measurer: TextMeasurer, glyph: String, family: FontFamily, heightPx: Float, density: Density): TextLayoutResult {
    val fontSize = with(density) { (heightPx * GLYPH_HEIGHT_SHARE).toSp() }
    return measurer.measure(glyph, TextStyle(fontFamily = family, fontSize = fontSize), density = density)
}

/** Draws [layout] centred in the scope. */
internal fun DrawScope.drawGlyph(layout: TextLayoutResult, color: Color) = drawText(
    textLayoutResult = layout,
    color = color,
    topLeft = Offset((size.width - layout.size.width) / 2f, (size.height - layout.size.height) / 2f),
)

/** Renders [glyph] onto a small grid with the canvas's aspect ratio and reads back where the ink is. */
internal fun renderGlyphMask(measurer: TextMeasurer, glyph: String, family: FontFamily, canvas: IntSize, density: Density): GlyphMask {
    val height = HandwritingRules.MASK_HEIGHT
    val width = max(1, (height * canvas.width / canvas.height.toFloat()).roundToInt())
    val layout = glyphLayout(measurer, glyph, family, height.toFloat(), density)
    val bitmap = ImageBitmap(width, height)
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(bitmap), Size(width.toFloat(), height.toFloat())) { drawGlyph(layout, Color.Black) }
    val pixels = IntArray(width * height).also { bitmap.readPixels(it) }
    return GlyphMask(width, height, BooleanArray(pixels.size) { (pixels[it] ushr ALPHA_SHIFT) >= INK_ALPHA })
}
