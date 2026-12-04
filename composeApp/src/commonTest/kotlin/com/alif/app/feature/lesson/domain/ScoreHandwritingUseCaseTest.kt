package com.alif.app.feature.lesson.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScoreHandwritingUseCaseTest {
    private val score = ScoreHandwritingUseCase()

    /** A 64 × 64 grid with an Alif-like bar: 4 cells wide, rows 10..54. */
    private val bar = GlyphMask(SIZE, SIZE, BooleanArray(SIZE * SIZE) { i -> i % SIZE in 30..33 && i / SIZE in 10..54 })

    private fun line(x0: Float, y0: Float, x1: Float, y1: Float) = listOf(StrokePoint(x0, y0), StrokePoint(x1, y1))
    private val centre = 31.5f / SIZE

    @Test fun neatTraceScoresHigh() {
        val result = score(bar, listOf(line(centre, 10f / SIZE, centre, 54f / SIZE)))
        assertTrue(result >= 90, "was $result")
    }

    @Test fun strokeAwayFromTheLetterScoresNearZero() {
        val result = score(bar, listOf(line(0.1f, 0.15f, 0.1f, 0.85f)))
        assertTrue(result < 10, "was $result")
    }

    @Test fun halfATraceDoesNotPass() {
        val result = score(bar, listOf(line(centre, 10f / SIZE, centre, 32f / SIZE)))
        assertTrue(result < 70, "was $result")
    }

    @Test fun scribblingOverEverythingDoesNotPass() {
        val scribble = (0 until SIZE step 4).map { y -> line(0f, y / SIZE.toFloat(), 1f, y / SIZE.toFloat()) }
        val result = score(bar, scribble)
        assertTrue(result < 70, "was $result")
    }

    @Test fun nothingDrawnScoresZero() {
        assertEquals(0, score(bar, emptyList()))
        assertEquals(0, score(bar, listOf(emptyList())))
    }

    @Test fun aTapCountsAsADot() {
        val dot = GlyphMask(SIZE, SIZE, BooleanArray(SIZE * SIZE) { i -> i % SIZE in 30..33 && i / SIZE in 30..33 })
        val result = score(dot, listOf(listOf(StrokePoint(centre, centre))))
        assertTrue(result >= 90, "was $result")
    }

    private companion object {
        const val SIZE = 64
    }
}
