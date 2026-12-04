package com.alif.app.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.alif.app.core.ui.theme.AlifBrushes
import com.alif.app.core.ui.theme.AlifColors
import com.alif.app.core.ui.theme.arabicHero

/**
 * The ALIF logo from the sign-in design: a double gold mihrab arch with a star on top and an
 * Arabic letter inside. Keep the 116 × 152 aspect ratio when sizing it.
 */
@Composable
fun AlifLogoArch(letter: String, modifier: Modifier = Modifier) {
    val art = remember { LogoArchArt() }
    Box(
        modifier = modifier.clearAndSetSemantics { }.drawBehind { drawLogoArch(art) },
        contentAlignment = Alignment.Center,
    ) {
        Text(letter, style = MaterialTheme.typography.arabicHero, color = AlifColors.Ivory)
    }
}

// Paths copied from the Stitch SVG (116 × 152 view box).
private class LogoArchArt {
    val outer: Path = PathParser().parsePathString("M8 144 V68 C8 32 28 8 58 8 C88 8 108 32 108 68 V144 Z").toPath()
    val inner: Path = PathParser().parsePathString("M14 140 V69 C14 36 32 14 58 14 C84 14 102 36 102 69 V140 Z").toPath()
    val star: Path = PathParser().parsePathString("M58 3 L61 9 L67 11 L62 15 L64 21 L58 18 L52 21 L54 15 L49 11 L55 9 Z").toPath()
}

private object LogoArch {
    const val WIDTH = 116f
    const val HEIGHT = 152f
    const val RIM = 1.5f
    const val INNER_RIM = 1f
    const val OUTER_BASE_Y = 144f
    const val INNER_BASE_Y = 140f
    const val OUTER_LEFT = 8f
    const val OUTER_RIGHT = 108f
    const val INNER_LEFT = 14f
    const val INNER_RIGHT = 102f
}

private fun DrawScope.drawLogoArch(art: LogoArchArt) {
    drawRect(AlifBrushes.GoldGlow)
    val scale = minOf(size.width / LogoArch.WIDTH, size.height / LogoArch.HEIGHT)
    val left = (size.width - LogoArch.WIDTH * scale) / 2
    val top = (size.height - LogoArch.HEIGHT * scale) / 2
    withTransform({
        translate(left, top)
        scale(scale, scale, pivot = Offset.Zero)
    }) {
        drawArchShapes(art)
    }
}

private fun DrawScope.drawArchShapes(art: LogoArchArt) {
    drawPath(art.outer, AlifColors.ArchNight)
    drawPath(art.outer, AlifColors.Gold, style = Stroke(LogoArch.RIM, cap = StrokeCap.Round))
    drawPath(art.inner, AlifColors.GoldRimInner, style = Stroke(LogoArch.INNER_RIM, cap = StrokeCap.Round))
    drawPath(art.star, AlifColors.GoldStar)
    drawLine(
        AlifColors.Gold,
        Offset(LogoArch.OUTER_LEFT, LogoArch.OUTER_BASE_Y),
        Offset(LogoArch.OUTER_RIGHT, LogoArch.OUTER_BASE_Y),
        strokeWidth = LogoArch.RIM,
        cap = StrokeCap.Round,
    )
    drawLine(
        AlifColors.GoldRimInner,
        Offset(LogoArch.INNER_LEFT, LogoArch.INNER_BASE_Y),
        Offset(LogoArch.INNER_RIGHT, LogoArch.INNER_BASE_Y),
        strokeWidth = LogoArch.INNER_RIM,
    )
}
