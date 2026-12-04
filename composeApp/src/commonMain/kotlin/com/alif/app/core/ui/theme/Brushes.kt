package com.alif.app.core.ui.theme

import androidx.compose.ui.graphics.Brush

/** Gradients from the style guide. Each one stretches to whatever it is drawn on. */
object AlifBrushes {
    /** Primary buttons: midnight → periwinkle, start to end. */
    val Primary: Brush = Brush.horizontalGradient(listOf(AlifColors.MidnightLapis, AlifColors.Periwinkle))

    /** Selected tiles and chapter badges: the same pair at 135°. */
    val PrimaryDiagonal: Brush = Brush.linearGradient(listOf(AlifColors.MidnightLapis, AlifColors.Periwinkle))

    /** Active chapter badge on Home: pale gold → gold → bronze at 135°. */
    val GoldBadge: Brush = Brush.linearGradient(listOf(AlifColors.GoldPale, AlifColors.Gold, AlifColors.Bronze))

    /** Offline Voice Setup: the night card. */
    val NightCard: Brush = Brush.verticalGradient(listOf(AlifColors.NightTop, AlifColors.NightBottom))

    /** "Did you know?" card: ivory into stone. */
    val IvoryToStone: Brush = Brush.horizontalGradient(listOf(AlifColors.Ivory, AlifColors.Stone))

    /** Sign-in night sky. */
    val Night: Brush = Brush.verticalGradient(listOf(AlifColors.NightTop, AlifColors.NightMid, AlifColors.NightBottom))

    /** Welcome hero arch body. */
    val HeroArch: Brush = Brush.verticalGradient(
        0f to AlifColors.MidnightLapis,
        0.5f to AlifColors.MidnightLapis,
        1f to AlifColors.Periwinkle,
    )

    /** Welcome: pale blue into pale gold into the parchment page, at the top of the screen. */
    val WelcomeAtmosphere: Brush = Brush.verticalGradient(
        0f to AlifColors.PaleIndigo.copy(alpha = 0.45f),
        0.5f to AlifColors.GoldWash.copy(alpha = 0.35f),
        1f to AlifColors.Parchment,
    )

    /** Welcome plaque body: midnight → lapis → periwinkle at 135°. */
    val WelcomePlaque: Brush = Brush.linearGradient(listOf(AlifColors.NightTop, AlifColors.MidnightLapis, AlifColors.Periwinkle))

    /** Gold rim of the welcome plaque, fading towards the bottom. */
    val PlaqueRim: Brush = Brush.verticalGradient(
        listOf(AlifColors.GoldLight, AlifColors.Gold, AlifColors.GoldLight.copy(alpha = 0.4f)),
    )

    /** Warm light behind the art inside the welcome plaque. */
    val PlaqueGlow: Brush = Brush.radialGradient(listOf(AlifColors.PlaqueGlow, AlifColors.Transparent))

    /** Softer canopy on Home that fades out completely. */
    val HomeCanopy: Brush = Brush.verticalGradient(
        0f to AlifColors.PaleIndigo.copy(alpha = 0.3f),
        0.5f to AlifColors.Ivory.copy(alpha = 0.4f),
        1f to AlifColors.Transparent,
    )

    /** Teacher card on Home: pale blue fading into white. */
    val TeacherCard: Brush = Brush.verticalGradient(
        0f to AlifColors.PaleIndigoOnParchment,
        0.5f to AlifColors.White,
        1f to AlifColors.White,
    )

    /** Warm light behind the crescent and the logo arch. */
    val GoldGlow: Brush = Brush.radialGradient(listOf(AlifColors.GoldGlow, AlifColors.Transparent))

    /** Softer warm light behind the teacher and the hero letter. */
    val GoldHalo: Brush = Brush.radialGradient(listOf(AlifColors.GoldHalo, AlifColors.Transparent))

    /** Chapter hero card: deep lapis → midnight → periwinkle at 135°. */
    val HeroCard: Brush = Brush.linearGradient(listOf(AlifColors.DeepLapis, AlifColors.MidnightLapis, AlifColors.Periwinkle))

    /** Inside the hero card's arch: light at the top, shade at the foot. */
    val HeroCardArch: Brush = Brush.verticalGradient(
        listOf(AlifColors.White.copy(alpha = 0.12f), AlifColors.Transparent, AlifColors.DeepLapis.copy(alpha = 0.15f)),
    )

    /** Mastery bar fill: pale sky → gold. */
    val MasteryFill: Brush = Brush.horizontalGradient(listOf(AlifColors.SkyIndigo, AlifColors.GoldPale))

    /** Big mic button. */
    val Mic: Brush = Brush.linearGradient(listOf(AlifColors.MidnightLapis, AlifColors.LapisBright))

    /** Gold rim of the teacher's arch, fading to nothing at the foot. */
    val ArchRim: Brush = Brush.verticalGradient(
        listOf(AlifColors.GoldLight, AlifColors.GoldLight.copy(alpha = 0.4f), AlifColors.Transparent),
    )

    /** Sadaqah Jariyah card on Profile: night lapis → deep lapis → ink, top to bottom. */
    val SadaqahCard: Brush = Brush.verticalGradient(listOf(AlifColors.NightLapis, AlifColors.DeepLapis, AlifColors.NightInk))

    /** Gold "Invite friends" button: gold → soft gold → gold. */
    val GoldButton: Brush = Brush.horizontalGradient(listOf(AlifColors.Gold, AlifColors.GoldSoft, AlifColors.Gold))

    /** Gold ring around the learner's photo on Profile. */
    val AvatarGoldRing: Brush = Brush.linearGradient(listOf(AlifColors.GoldLight, AlifColors.GoldPale, AlifColors.Bronze))

    /** Vignette over the bottom of the teacher's arch. */
    val ArchVignette: Brush = Brush.verticalGradient(listOf(AlifColors.Transparent, AlifColors.Transparent, AlifColors.NightVeil))
}
