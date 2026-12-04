package com.alif.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alif.app.core.ui.responsive.LocalScreenUtil
import com.alif.app.resources.Res
import com.alif.app.resources.amiri_bold
import com.alif.app.resources.amiri_regular
import com.alif.app.resources.inter_bold
import com.alif.app.resources.inter_medium
import com.alif.app.resources.inter_regular
import com.alif.app.resources.inter_semibold
import com.alif.app.resources.newsreader_italic
import com.alif.app.resources.newsreader_medium
import com.alif.app.resources.newsreader_regular
import com.alif.app.resources.newsreader_semibold
import org.jetbrains.compose.resources.Font

/**
 * Fonts from the brief (all SIL Open Font License, files in composeResources/font):
 * Newsreader for headings, Inter for UI text, Amiri for every Arabic glyph.
 */
object AlifFonts {
    val Heading: FontFamily
        @Composable get() = FontFamily(
            Font(Res.font.newsreader_regular, FontWeight.Normal),
            Font(Res.font.newsreader_medium, FontWeight.Medium),
            Font(Res.font.newsreader_semibold, FontWeight.SemiBold),
            Font(Res.font.newsreader_italic, FontWeight.Normal, FontStyle.Italic),
        )

    val Body: FontFamily
        @Composable get() = FontFamily(
            Font(Res.font.inter_regular, FontWeight.Normal),
            Font(Res.font.inter_medium, FontWeight.Medium),
            Font(Res.font.inter_semibold, FontWeight.SemiBold),
            Font(Res.font.inter_bold, FontWeight.Bold),
        )

    val Arabic: FontFamily
        @Composable get() = FontFamily(
            Font(Res.font.amiri_regular, FontWeight.Normal),
            Font(Res.font.amiri_bold, FontWeight.Bold),
        )
}

/** The Stitch type scale on Material slots, scaled once per screen size (like flutter_screenutil's `.sp`). */
@Composable
internal fun rememberAlifTypography(): Typography {
    val heading = AlifFonts.Heading
    val body = AlifFonts.Body
    val scale = LocalScreenUtil.current.scaleText
    return remember(heading, body, scale) { alifTypography(heading, body, scale) }
}

// Sizes are the design values at 393 × 852; `scaled()` applies the screen's text scale.
private fun alifTypography(heading: FontFamily, body: FontFamily, scale: Float): Typography {
    fun TextStyle.scaled() = copy(fontSize = fontSize * scale, lineHeight = lineHeight * scale)
    return Typography(
        // [display-lg]
        displayLarge = TextStyle(fontFamily = heading, fontSize = 34.sp, lineHeight = 42.sp, letterSpacing = (-0.02).em).scaled(),
        // [display-md] + tracking-tight: screen headings
        displayMedium = TextStyle(fontFamily = heading, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = (-0.025).em).scaled(),
        // Age tiles
        displaySmall = TextStyle(fontFamily = heading, fontSize = 26.sp, lineHeight = 32.sp).scaled(),
        headlineLarge = TextStyle(fontFamily = heading, fontSize = 30.sp, lineHeight = 36.sp).scaled(),
        headlineMedium = TextStyle(fontFamily = heading, fontSize = 24.sp, lineHeight = 30.sp).scaled(),
        // [headline-sm] section titles
        headlineSmall = TextStyle(fontFamily = heading, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp).scaled(),
        // [title-md] card titles, top bar titles (Inter: serif stays for large headings only)
        titleLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp).scaled(),
        // Option rows and social buttons
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp).scaled(),
        titleSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 19.sp).scaled(),
        // [body-lg] / [body-md]
        bodyLarge = TextStyle(fontFamily = body, fontSize = 16.sp, lineHeight = 24.sp).scaled(),
        bodyMedium = TextStyle(fontFamily = body, fontSize = 14.sp, lineHeight = 20.sp).scaled(),
        bodySmall = TextStyle(fontFamily = body, fontSize = 12.5.sp, lineHeight = 20.sp).scaled(),
        // Primary buttons
        labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp).scaled(),
        // [label-md] eyebrows, small bold copy
        labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp).scaled(),
        // [label-sm] meta labels, tabs
        labelSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.02.em).scaled(),
    )
}
