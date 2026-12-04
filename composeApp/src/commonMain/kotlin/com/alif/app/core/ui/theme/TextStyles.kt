package com.alif.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import com.alif.app.core.ui.responsive.ssp

/*
 * Extra text styles the Material slots don't cover, read like the others:
 * `MaterialTheme.typography.wordmark`. Arabic styles always use AlifFonts.Arabic (Amiri) with
 * generous line height so dots and harakat never collide.
 */

/** "ALIF" wordmark. */
val Typography.wordmark: TextStyle
    @Composable get() = TextStyle(
        fontFamily = AlifFonts.Heading,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.ssp,
        lineHeight = 32.ssp,
        letterSpacing = 0.28.em,
    )

/** "Learn Arabic, one letter at a time." */
val Typography.tagline: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Heading, fontStyle = FontStyle.Italic, fontSize = 15.ssp, lineHeight = 22.ssp)

/** Legal and other fine print. */
val Typography.caption: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Body, fontSize = 11.ssp, lineHeight = 18.ssp)

/** Small caps-style label above a heading ("STEP 1 OF 3", "WHY ALIF"). */
val Typography.eyebrow: TextStyle
    @Composable get() = labelMedium.copy(letterSpacing = 0.1.em)

/** Smaller eyebrow inside cards ("CHAPTER 1", "WELCOME TO ALIF"). */
val Typography.eyebrowSmall: TextStyle
    @Composable get() = labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.em)

/** Text inside note cards and teacher tips. */
val Typography.noteText: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Body, fontWeight = FontWeight.Medium, fontSize = 12.ssp, lineHeight = 18.ssp)

/** Body copy with relaxed leading (subtitles). */
val Typography.bodyRelaxed: TextStyle
    @Composable get() = bodyMedium.copy(lineHeight = 23.ssp)

/** Noor's quote on Home. */
val Typography.quote: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Heading, fontStyle = FontStyle.Italic, fontSize = 18.ssp, lineHeight = 29.ssp)

/** The big letter inside the logo arch, with a soft ivory glow. */
val Typography.arabicHero: TextStyle
    @Composable get() = TextStyle(
        fontFamily = AlifFonts.Arabic,
        fontSize = 68.ssp,
        lineHeight = 80.ssp,
        shadow = Shadow(color = AlifColors.IvoryMuted.copy(alpha = 0.35f), offset = Offset(0f, 2f), blurRadius = 12f),
    )

/** أَنْتِ / أَنْتَ on the address tiles. */
val Typography.arabicDisplay: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Arabic, fontSize = 46.ssp, lineHeight = 72.ssp)

/** اقرأ inside the Welcome plaque. */
val Typography.arabicPlaque: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Arabic, fontSize = 64.ssp, lineHeight = 84.ssp)

/** A Qur'an verse or hadith on its card. */
val Typography.arabicVerse: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Arabic, fontSize = 30.ssp, lineHeight = 50.ssp, textAlign = TextAlign.Center)

/** A short run of letters ("ا ب ت") above artwork. */
val Typography.arabicLetters: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Arabic, fontSize = 24.ssp, lineHeight = 36.ssp, letterSpacing = 0.1.em)

/** Welcome page headings (Stitch: headline-iqra). */
val Typography.welcomeTitle: TextStyle
    @Composable get() = headlineLarge.copy(fontWeight = FontWeight.Medium, letterSpacing = (-0.015).em)

/** English meaning under a verse or hadith. */
val Typography.meaning: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Heading, fontSize = 20.ssp, lineHeight = 28.ssp)

/** Latin transliteration under Arabic text. */
val Typography.transliteration: TextStyle
    @Composable get() = bodyMedium.copy(fontStyle = FontStyle.Italic)

/** Supporting line under a heading or card (Stitch: subtext-md). */
val Typography.subtext: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Body, fontSize = 15.ssp, lineHeight = 23.ssp)

/** Bold Arabic in badges and the language list. */
val Typography.arabicCallout: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Arabic, fontWeight = FontWeight.Bold, fontSize = 20.ssp, lineHeight = 34.ssp)

/** Small Arabic words next to English (دين, دنيا, the letter in a button). */
val Typography.arabicInline: TextStyle
    @Composable get() = TextStyle(fontFamily = AlifFonts.Arabic, fontSize = 17.ssp, lineHeight = 26.ssp)
