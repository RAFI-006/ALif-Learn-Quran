package com.alif.app.core.ui.responsive

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp

/**
 * flutter_screenutil-style scaling for Compose Multiplatform (iOS + Android) — our "MediaQuery".
 * Designs are made at iPhone 15 size (393 × 852 dp). Usage inside composables:
 *   Modifier.padding(horizontal = 20.w, vertical = 16.h)   // horizontal / vertical, scaled
 *   RoundedCornerShape(24.r), Modifier.size(44.r)           // radii and square things: the smaller factor
 *   fontSize = 16.ssp                                       // text, clamped so it stays readable
 *
 * Factors are clamped: small phones keep comfortable touch targets, tablets and foldables don't blow
 * the design up. On screens wider than [contentWidth] the content is centred (see AlifScreen).
 * The window size is measured (BoxWithConstraints), so rotation, split screen and foldables update it.
 */
@Immutable
data class ScreenUtil(
    val screenWidth: Dp,
    val screenHeight: Dp,
    val designWidth: Dp = DesignWidth,
    val designHeight: Dp = DesignHeight,
) {
    /** Width the content is laid out in: the screen on phones, a phone-sized column on tablets. */
    val contentWidth: Dp get() = min(screenWidth, MaxContentWidth)
    val scaleW: Float get() = (contentWidth / designWidth).coerceIn(MIN_SCALE, MAX_SCALE)
    val scaleH: Float get() = (screenHeight / designHeight).coerceIn(MIN_SCALE, MAX_SCALE)
    val scaleR: Float get() = minOf(scaleW, scaleH)
    val scaleText: Float get() = scaleR.coerceIn(MIN_TEXT_SCALE, MAX_TEXT_SCALE)
    val isCompact: Boolean get() = screenWidth < CompactWidth
    val isTablet: Boolean get() = screenWidth >= TabletWidth

    companion object {
        val DesignWidth = 393.dp
        val DesignHeight = 852.dp
        val MaxContentWidth = 520.dp
        val CompactWidth = 360.dp
        val TabletWidth = 600.dp
        const val MIN_SCALE = 0.85f
        const val MAX_SCALE = 1.3f
        const val MIN_TEXT_SCALE = 0.85f
        const val MAX_TEXT_SCALE = 1.2f
    }
}

val LocalScreenUtil = staticCompositionLocalOf { ScreenUtil(ScreenUtil.DesignWidth, ScreenUtil.DesignHeight) }

@Composable
fun ProvideScreenUtil(content: @Composable () -> Unit) {
    BoxWithConstraints {
        val util = ScreenUtil(screenWidth = maxWidth, screenHeight = maxHeight)
        CompositionLocalProvider(LocalScreenUtil provides util) { content() }
    }
}

val Number.w: Dp @Composable get() = (toFloat() * LocalScreenUtil.current.scaleW).dp
val Number.h: Dp @Composable get() = (toFloat() * LocalScreenUtil.current.scaleH).dp
val Number.r: Dp @Composable get() = (toFloat() * LocalScreenUtil.current.scaleR).dp
val Number.ssp: TextUnit @Composable get() = (toFloat() * LocalScreenUtil.current.scaleText).sp
