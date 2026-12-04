package com.alif.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.alif.app.core.ui.responsive.h
import com.alif.app.core.ui.responsive.r
import com.alif.app.core.ui.responsive.w
import com.alif.app.core.ui.theme.AlifColors
import kotlin.math.roundToInt

/**
 * Mastery track with a gold tick where the next letter unlocks (80%). [fraction] and
 * [tickFraction] are 0..1. [tickLabel] adds a small tag above the tick (the hero card's "80% req").
 */
@Composable
fun AlifMasteryBar(
    fraction: Float,
    tickFraction: Float,
    track: Color,
    fill: Brush,
    modifier: Modifier = Modifier,
    thickness: Dp = 6.h,
    tickLabel: String? = null,
) {
    Column(modifier.fillMaxWidth().semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f) }) {
        tickLabel?.let { TickTag(it, tickFraction) }
        Box(Modifier.fillMaxWidth().height(thickness * TICK_TO_TRACK), contentAlignment = Alignment.CenterStart) {
            Box(Modifier.fillMaxWidth().height(thickness).clip(CircleShape).background(track))
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(thickness).clip(CircleShape).background(fill))
            Box(Modifier.fillMaxHeight().centredAt(tickFraction).width(TICK_WIDTH.w).clip(CircleShape).background(AlifColors.GoldLight))
        }
    }
}

@Composable
private fun TickTag(text: String, tickFraction: Float) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = AlifColors.GoldPale,
        maxLines = 1,
        modifier = Modifier
            .centredAt(tickFraction)
            .padding(bottom = 2.h)
            .clip(RoundedCornerShape(4.r))
            .background(AlifColors.DeepLapis)
            .padding(horizontal = 6.w, vertical = 1.h),
    )
}

/** Places the child centred on [fraction] of the available width, kept inside the edges. */
private fun Modifier.centredAt(fraction: Float) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0))
    val width = constraints.maxWidth
    val x = (width * fraction - placeable.width / 2f).roundToInt().coerceIn(0, (width - placeable.width).coerceAtLeast(0))
    layout(width, placeable.height) { placeable.place(x, 0) }
}

private const val TICK_TO_TRACK = 2f
private const val TICK_WIDTH = 2.5f
