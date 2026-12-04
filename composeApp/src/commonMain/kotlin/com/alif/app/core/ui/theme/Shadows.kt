package com.alif.app.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * Soft shadows from the Stitch designs (CSS box-shadow → Modifier.dropShadow). Shadows are not
 * scaled: they are optical, not layout. Only use them under opaque surfaces.
 */
object AlifShadows {
    /** Resting cards and rows: 0 2 12 lapis 4%. */
    val Soft = Shadow(radius = 12.dp, color = AlifColors.MidnightLapis.copy(alpha = 0.04f), offset = DpOffset(0.dp, 2.dp))

    /** Small lift (Tailwind shadow-sm). */
    val Small = Shadow(radius = 3.dp, color = Color.Black.copy(alpha = 0.08f), offset = DpOffset(0.dp, 1.dp))

    /** Selected row: 0 4 16 lapis 8%. */
    val Raised = Shadow(radius = 16.dp, color = AlifColors.MidnightLapis.copy(alpha = 0.08f), offset = DpOffset(0.dp, 4.dp))

    /** Primary button: 0 8 24 lapis 18%. */
    val Button = Shadow(radius = 24.dp, color = AlifColors.MidnightLapis.copy(alpha = 0.18f), offset = DpOffset(0.dp, 8.dp))

    /** Selected gradient tile: 0 10 24 lapis 18%. */
    val Hero = Shadow(radius = 24.dp, color = AlifColors.MidnightLapis.copy(alpha = 0.18f), offset = DpOffset(0.dp, 10.dp))

    /** Top bars: 0 1 8 lapis 4%. */
    val Bar = Shadow(radius = 8.dp, color = AlifColors.DeepLapis.copy(alpha = 0.04f), offset = DpOffset(0.dp, 1.dp))

    /** Lesson sheet over the night sky, cast upwards: 0 -10 30 night 22%. */
    val Sheet = Shadow(radius = 30.dp, color = AlifColors.NightTop.copy(alpha = 0.22f), offset = DpOffset(0.dp, (-10).dp))

    /** Teacher arch and caption card on the night sky: 0 12 36 deep lapis 60%. */
    val Night = Shadow(radius = 36.dp, color = AlifColors.DeepLapis.copy(alpha = 0.6f), offset = DpOffset(0.dp, 12.dp))

    /** Bottom tab bar, cast upwards: 0 -2 12 lapis 4%. */
    val BarUp = Shadow(radius = 12.dp, color = AlifColors.DeepLapis.copy(alpha = 0.04f), offset = DpOffset(0.dp, (-2).dp))
}
