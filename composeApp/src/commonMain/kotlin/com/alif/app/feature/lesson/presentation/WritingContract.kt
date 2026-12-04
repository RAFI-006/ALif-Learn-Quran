package com.alif.app.feature.lesson.presentation

import com.alif.app.core.presentation.UiEffect
import com.alif.app.core.presentation.UiIntent
import com.alif.app.core.presentation.UiState
import com.alif.app.feature.lesson.domain.GlyphMask
import com.alif.app.feature.lesson.domain.StrokePoint

/** The writing canvas sheet of the lesson (Stitch: ALIF - Letter 1 Lesson (Write Step)). */
data class WritingState(
    val glyph: String,
    val letterName: String,
    val strokes: List<List<StrokePoint>> = emptyList(),
    val isGuideReady: Boolean = false,
    val isDemoing: Boolean = false,
) : UiState {
    val canUndo: Boolean get() = strokes.isNotEmpty()
    val canCheck: Boolean get() = isGuideReady && strokes.any { it.isNotEmpty() }
}

sealed interface WritingIntent : UiIntent {
    /** The canvas measured the grey guide letter; checking can start. */
    data class GuideReady(val mask: GlyphMask) : WritingIntent
    data class StartStroke(val point: StrokePoint) : WritingIntent
    data class ExtendStroke(val point: StrokePoint) : WritingIntent
    data object Undo : WritingIntent
    data object Clear : WritingIntent
    data object ShowMe : WritingIntent
    data object Check : WritingIntent
    data object Close : WritingIntent
}

sealed interface WritingEffect : UiEffect {
    data class Checked(val score: Int) : WritingEffect
    data object DemoStarted : WritingEffect
    data object Closed : WritingEffect
}
