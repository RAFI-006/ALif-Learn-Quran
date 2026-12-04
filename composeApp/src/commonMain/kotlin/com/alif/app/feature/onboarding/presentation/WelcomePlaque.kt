package com.alif.app.feature.onboarding.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import com.alif.app.core.ui.responsive.*
import com.alif.app.core.ui.theme.*
import com.alif.app.resources.Res
import com.alif.app.resources.img_open_book
import com.alif.app.resources.img_qandil
import com.alif.app.resources.welcome_alif_letters
import com.alif.app.resources.welcome_iqra_arabic
import com.alif.app.resources.welcome_iqra_caption
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The 264 × 180 midnight plaque at the top of every welcome page: gold rim, faint eight-point star,
 * warm glow in the middle, and the page's artwork on top.
 */
@Composable
internal fun WelcomePlaque(content: @Composable BoxScope.() -> Unit) {
    val rim = RoundedCornerShape(24.r)
    Box(
        modifier = Modifier
            .size(264.r, 180.r)
            .dropShadow(rim, AlifShadows.Raised)
            .clip(rim)
            .background(AlifBrushes.PlaqueRim)
            .padding(1.5.r)
            .clip(RoundedCornerShape(22.5.r))
            .background(AlifBrushes.WelcomePlaque),
        contentAlignment = Alignment.Center,
    ) {
        PlaqueStarPattern(Modifier.matchParentSize())
        Box(Modifier.size(128.r).background(AlifBrushes.PlaqueGlow))
        content()
    }
}

/** 1/3: اقرأ in gold, a small diamond ornament and "Iqra’ · Read". */
@Composable
internal fun IqraPlaqueArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(Res.string.welcome_iqra_arabic), style = MaterialTheme.typography.arabicPlaque, color = AlifColors.GoldLight)
        PlaqueOrnament()
        Text(
            text = stringResource(Res.string.welcome_iqra_caption),
            style = MaterialTheme.typography.tagline,
            color = AlifColors.MistIndigo,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.h),
        )
    }
}

/** 2/3: a hanging mosque lamp. */
@Composable
internal fun QandilPlaqueArt() {
    Image(
        painter = painterResource(Res.drawable.img_qandil),
        contentDescription = null,
        colorFilter = ColorFilter.tint(AlifColors.GoldLight),
        modifier = Modifier.size(144.r),
    )
}

/** 3/3: ا ب ت rising from an open book. */
@Composable
internal fun BookPlaqueArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(Res.string.welcome_alif_letters), style = MaterialTheme.typography.arabicLetters, color = AlifColors.GoldLight)
        Image(painterResource(Res.drawable.img_open_book), contentDescription = null, modifier = Modifier.size(112.r, 80.r))
    }
}

/** ── ◆ ── under اقرأ. */
@Composable
private fun PlaqueOrnament() {
    Row(
        modifier = Modifier.alpha(AlifAlpha.PLAQUE_ORNAMENT),
        horizontalArrangement = Arrangement.spacedBy(4.w),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(16.w).height(1.r).background(AlifColors.GoldLight))
        Box(Modifier.size(4.r).rotate(DIAMOND_TURN).background(AlifColors.GoldLight))
        Box(Modifier.width(16.w).height(1.r).background(AlifColors.GoldLight))
    }
}

@Composable
private fun PlaqueStarPattern(modifier: Modifier) {
    Canvas(modifier.graphicsLayer { alpha = AlifAlpha.ARCH_PATTERN }) { drawPlaqueStar(AlifColors.GoldPale) }
}

/** Two overlapping squares (an eight-point star) inside a dashed ring, on the plaque's 264 × 180 grid. */
private fun DrawScope.drawPlaqueStar(color: Color) {
    val unit = size.height / PLAQUE_GRID_HEIGHT
    val side = STAR_SQUARE * unit
    val square = Size(side, side)
    val topLeft = center - Offset(side / 2, side / 2)
    val stroke = Stroke(width = STAR_STROKE * unit)
    drawRect(color, topLeft, square, style = stroke)
    rotate(DIAMOND_TURN) { drawRect(color, topLeft, square, style = stroke) }
    drawCircle(color, radius = STAR_RING * unit, style = dashedStroke(unit))
}

private fun dashedStroke(unit: Float) = Stroke(
    width = STAR_STROKE * unit,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(STAR_DASH * unit, STAR_GAP * unit)),
)

// Geometry of the Stitch plaque SVG, in its view-box units.
private const val PLAQUE_GRID_HEIGHT = 180f
private const val STAR_SQUARE = 104f
private const val STAR_RING = 72f
private const val STAR_STROKE = 0.85f
private const val STAR_DASH = 2f
private const val STAR_GAP = 3f
private const val DIAMOND_TURN = 45f
