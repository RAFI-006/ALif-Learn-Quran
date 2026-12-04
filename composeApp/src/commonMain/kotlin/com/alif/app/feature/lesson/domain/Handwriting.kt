 package com.alif.app.feature.lesson.domain

import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** A point of a pen stroke, as a fraction (0..1) of the canvas width and height. */
data class StrokePoint(val x: Float, val y: Float)

/**
 * Where the target letter has ink, on a small grid laid over the whole canvas (row by row).
 * Made once by the writing canvas from the same glyph it shows as the grey guide.
 */
class GlyphMask(val width: Int, val height: Int, private val cells: BooleanArray) {
    init {
        require(cells.size == width * height) { "Mask needs width × height cells" }
    }

    val inkCount: Int = cells.count { it }

    operator fun get(x: Int, y: Int): Boolean = x in 0 until width && y in 0 until height && cells[y * width + x]
}

/** Tuning of the tracing check. Change here (not in the UI) and re-run HandwritingScorerTest. */
object HandwritingRules {
    /** Rows of the mask grid; columns follow the canvas aspect ratio. */
    const val MASK_HEIGHT = 64

    /** Pen radius in grid cells: a finger stroke is wide. */
    const val PEN_RADIUS = 3

    /** How far (cells) ink may stray from the letter and still count as on it. */
    const val TOLERANCE = 4

    /** Covering this share of the letter counts as fully traced (dots and thin ends are easy to miss). */
    const val FULL_COVERAGE = 0.85f

    /** Distance between sampled points along a stroke, in cells. */
    const val STEP = 0.5f
}

/**
 * MVP handwriting check: a tracing score 0..100 = coverage × precision.
 * - coverage: how much of the letter the strokes went over (scaled so [HandwritingRules.FULL_COVERAGE] = 1);
 * - precision: how much of the ink stayed on or near the letter.
 * Scribbling everywhere covers the letter but has low precision; a neat partial trace has low coverage.
 */
class ScoreHandwritingUseCase {
    operator fun invoke(mask: GlyphMask, strokes: List<List<StrokePoint>>): Int {
        if (mask.inkCount == 0 || strokes.none { it.isNotEmpty() }) return 0
        val ink = rasterize(mask, strokes)
        val drawn = ink.count { it }
        if (drawn == 0) return 0
        val covered = countCells(mask) { x, y -> mask[x, y] && ink[y * mask.width + x] }
        val onLetter = countCells(mask) { x, y -> ink[y * mask.width + x] && mask.hasInkNear(x, y) }
        val coverage = min(1f, covered.toFloat() / mask.inkCount / HandwritingRules.FULL_COVERAGE)
        val precision = onLetter.toFloat() / drawn
        return (coverage * precision * PERCENT).roundToInt()
    }

    /** Every grid cell the pen touched. */
    private fun rasterize(mask: GlyphMask, strokes: List<List<StrokePoint>>): BooleanArray {
        val ink = BooleanArray(mask.width * mask.height)
        strokes.filter { it.isNotEmpty() }.forEach { stroke -> stroke.toCells(mask).forEach { (x, y) -> stamp(ink, mask, x, y) } }
        return ink
    }

    /** The stroke as grid positions, sampled densely enough that fast strokes leave no gaps. */
    private fun List<StrokePoint>.toCells(mask: GlyphMask): List<Pair<Float, Float>> {
        val cells = map { it.x * mask.width to it.y * mask.height }
        if (cells.size == 1) return cells
        return cells.zipWithNext().flatMap { (a, b) -> segment(a, b) }
    }

    private fun segment(a: Pair<Float, Float>, b: Pair<Float, Float>): List<Pair<Float, Float>> {
        val steps = max(1, ceil(hypot(b.first - a.first, b.second - a.second) / HandwritingRules.STEP).toInt())
        return (0..steps).map { i -> lerp(a.first, b.first, i / steps.toFloat()) to lerp(a.second, b.second, i / steps.toFloat()) }
    }

    private fun stamp(ink: BooleanArray, mask: GlyphMask, cx: Float, cy: Float) {
        val r = HandwritingRules.PEN_RADIUS
        for (y in (cy.toInt() - r)..(cy.toInt() + r)) for (x in (cx.toInt() - r)..(cx.toInt() + r)) {
            if (x in 0 until mask.width && y in 0 until mask.height && hypot(x - cx, y - cy) <= r) ink[y * mask.width + x] = true
        }
    }

    private fun GlyphMask.hasInkNear(x: Int, y: Int): Boolean {
        val r = HandwritingRules.TOLERANCE
        for (dy in -r..r) for (dx in -r..r) if (dx * dx + dy * dy <= r * r && this[x + dx, y + dy]) return true
        return false
    }

    private inline fun countCells(mask: GlyphMask, predicate: (Int, Int) -> Boolean): Int {
        var n = 0
        for (y in 0 until mask.height) for (x in 0 until mask.width) if (predicate(x, y)) n++
        return n
    }

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

    private companion object {
        const val PERCENT = 100f
    }
}
