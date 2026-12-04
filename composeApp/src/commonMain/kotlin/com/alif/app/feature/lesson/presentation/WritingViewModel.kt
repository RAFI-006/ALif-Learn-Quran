package com.alif.app.feature.lesson.presentation

import androidx.lifecycle.viewModelScope
import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.presentation.MviViewModel
import com.alif.app.feature.lesson.domain.GlyphMask
import com.alif.app.feature.lesson.domain.ScoreHandwritingUseCase
import com.alif.app.feature.lesson.domain.StrokePoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Strokes, undo/clear, the "Show me" demo and the tracing check for one letter. */
class WritingViewModel(
    glyph: String,
    private val scoreHandwriting: ScoreHandwritingUseCase,
) : MviViewModel<WritingState, WritingIntent, WritingEffect>(
    WritingState(glyph = glyph, letterName = Alphabet.byGlyph(glyph)?.name.orEmpty()),
) {
    private var mask: GlyphMask? = null
    private var demo: Job? = null

    override fun onIntent(intent: WritingIntent) = when (intent) {
        is WritingIntent.GuideReady -> useGuide(intent.mask)
        is WritingIntent.StartStroke -> setState { copy(strokes = strokes + listOf(listOf(intent.point))) }
        is WritingIntent.ExtendStroke -> setState { copy(strokes = strokes.extendLast(intent.point)) }
        WritingIntent.Undo -> setState { copy(strokes = strokes.dropLast(1)) }
        WritingIntent.Clear -> setState { copy(strokes = emptyList()) }
        WritingIntent.ShowMe -> showDemo()
        WritingIntent.Check -> check()
        WritingIntent.Close -> sendEffect(WritingEffect.Closed)
    }

    private fun useGuide(guide: GlyphMask) {
        mask = guide
        setState { copy(isGuideReady = true) }
    }

    /** Darkens the guide letter for a moment so the learner sees the full shape. */
    private fun showDemo() {
        demo?.cancel()
        setState { copy(isDemoing = true) }
        sendEffect(WritingEffect.DemoStarted)
        demo = viewModelScope.launch { endDemoLater() }
    }

    private suspend fun endDemoLater() {
        delay(DEMO_MS)
        setState { copy(isDemoing = false) }
    }

    private fun check() {
        val guide = mask ?: return
        if (!currentState.canCheck) return
        val score = scoreHandwriting(guide, currentState.strokes)
        setState { copy(strokes = emptyList()) }
        sendEffect(WritingEffect.Checked(score))
    }

    private fun List<List<StrokePoint>>.extendLast(point: StrokePoint): List<List<StrokePoint>> =
        if (isEmpty()) listOf(listOf(point)) else dropLast(1) + listOf(last() + point)

    private companion object {
        const val DEMO_MS = 1_800L
    }
}
