package com.alif.app.feature.lesson.presentation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
 * the tracing check. Both use one layout rule (font size = a share of the height, the letter's ink
 * centred), so the mask lines up with what the learner sees at any canvas size.
 */

/** Font size as a share of the canvas height. Amiri's line box is taller than the glyph; above ~0.75 tall letters get clipped. */
private const val GLYPH_HEIGHT_SHARE = 0.7f

/** Pixels at least this opaque count as ink (0..255). */
private const val INK_ALPHA = 64
private const val ALPHA_SHIFT = 24

/** The guide letter laid out for one canvas, with the centre of its ink inside the layout box. */
internal class GlyphGuide(val layout: TextLayoutResult, val inkCenter: Offset)

internal fun glyphGuide(measurer: TextMeasurer, glyph: String, family: FontFamily, heightPx: Float, density: Density): GlyphGuide {
    val fontSize = with(density) { (heightPx * GLYPH_HEIGHT_SHARE).toSp() }
    val layout = measurer.measure(glyph, TextStyle(fontFamily = family, fontSize = fontSize), density = density)
    return GlyphGuide(layout, layout.inkCenter(density))
}

/**
 * Draws the letter with its ink centred in the scope, both ways. Amiri's line box has room for marks
 * above and below, so centring the box would leave most letters low or high.
 */
internal fun DrawScope.drawGlyph(guide: GlyphGuide, color: Color) =
    drawText(textLayoutResult = guide.layout, color = color, topLeft = center - guide.inkCenter)

/** Draws the layout once off-screen and returns the centre of the pixels that have ink. */
private fun TextLayoutResult.inkCenter(density: Density): Offset {
    val width = max(1, size.width)
    val height = max(1, size.height)
    val bitmap = ImageBitmap(width, height)
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(bitmap), Size(width.toFloat(), height.toFloat())) { drawText(this@inkCenter, Color.Black) }
    val pixels = IntArray(width * height).also { bitmap.readPixels(it) }
    return pixels.inkBox(width)?.center ?: Offset(width / 2f, height / 2f)
}

/** Smallest box around the inked pixels of a [width]-wide image, or null if nothing is inked. */
private fun IntArray.inkBox(width: Int): Rect? {
    var left = Int.MAX_VALUE
    var top = Int.MAX_VALUE
    var right = -1
    var bottom = -1
    for (i in indices) {
        if (!isInk(this[i])) continue
        val x = i % width
        val y = i / width
        left = minOf(left, x)
        top = minOf(top, y)
        right = maxOf(right, x)
        bottom = maxOf(bottom, y)
    }
    return if (right < 0) null else Rect(left.toFloat(), top.toFloat(), right + 1f, bottom + 1f)
}

private fun isInk(pixel: Int) = (pixel ushr ALPHA_SHIFT) >= INK_ALPHA

/** Renders [glyph] onto a small grid with the canvas's aspect ratio and reads back where the ink is. */
internal fun renderGlyphMask(measurer: TextMeasurer, glyph: String, family: FontFamily, canvas: IntSize, density: Density): GlyphMask {
    val height = HandwritingRules.MASK_HEIGHT
    val width = max(1, (height * canvas.width / canvas.height.toFloat()).roundToInt())
    val guide = glyphGuide(measurer, glyph, family, height.toFloat(), density)
    val bitmap = ImageBitmap(width, height)
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(bitmap), Size(width.toFloat(), height.toFloat())) { drawGlyph(guide, Color.Black) }
    val pixels = IntArray(width * height).also { bitmap.readPixels(it) }
    return GlyphMask(width, height, BooleanArray(pixels.size) { isInk(pixels[it]) })
}
