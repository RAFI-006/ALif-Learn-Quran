package com.alif.app.core.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * "Midnight lapis" palette from the ALIF design brief, plus the Stitch "Illuminated Studio" tokens
 * the screens are built from (Stitch token name in brackets).
 */
object AlifColors {
    // Brief
    val Ivory = Color(0xFFF5F3EE)            // [surface-container-low] main light background
    val White = Color(0xFFFFFFFF)            // [surface-container-lowest] cards
    val Sunken = Color(0xFFECE9E2)
    val Hairline = Color(0xFFE4E0D6)
    val MidnightLapis = Color(0xFF1E2A4A)    // [primary-container]
    val Lapis = Color(0xFF3B4F82)            // [on-secondary-container] eyebrows
    val MistBlue = Color(0xFFA9B6D3)
    val PaleBlue = Color(0xFFE6EAF3)
    val Ink = Color(0xFF252A36)
    val Muted = Color(0xFF767B86)
    val Gold = Color(0xFFD9B875)
    val NightTop = Color(0xFF121A30)
    val NightBottom = Color(0xFF24345C)
    val Success = Color(0xFF2F7D5B)
    val Warning = Color(0xFFB7862C)
    val Error = Color(0xFF9A4A3A)

    // Stitch screens
    val Parchment = Color(0xFFFBF9F4)        // [surface] Home background
    val DeepLapis = Color(0xFF081534)        // [primary] headings, dark badges
    val Periwinkle = Color(0xFF495D91)       // [secondary] gradient end, icons
    val PaleIndigo = Color(0xFFDAE2FF)       // [secondary-fixed] selected tiles, avatar
    val PaleIndigoDim = Color(0xFFB2C5FF)    // [secondary-fixed-dim] small text on the selected gradient
    val MistIndigo = Color(0xFFBAC5EE)       // [primary-fixed-dim] labels on dark lapis
    val Slate = Color(0xFF45464E)            // [on-surface-variant] body text
    val Graphite = Color(0xFF76777F)         // [outline] quiet text
    val Charcoal = Color(0xFF1B1C19)         // [on-surface]
    val Stone = Color(0xFFF0EEE9)            // [surface-container]
    val StoneHigh = Color(0xFFEAE8E3)        // [surface-container-high]
    val StoneHighest = Color(0xFFE4E2DD)     // [surface-container-highest]
    val StoneDim = Color(0xFFDCDAD5)         // [surface-dim]
    val GoldLight = Color(0xFFE4C27E)        // [tertiary-fixed-dim] Bismillah, arch rim
    val GoldPale = Color(0xFFFFDF9F)         // [tertiary-fixed] check on dark
    val Bronze = Color(0xFFAC8E4F)           // [on-tertiary-container] small gold dots and icons
    val NightMid = Color(0xFF1A2645)
    val IvoryText = Color(0xFFF2F1EC)        // [inverse-on-surface] letters on dark badges
    val PaleIndigoOnIvory = Color(0xFFE8EAF7)     // [secondary-fixed/50] over ivory, opaque: selected rows
    val PaleIndigoOnParchment = Color(0xFFEBEEF9) // [secondary-fixed/50] over parchment, opaque: teacher card
    val SkyIndigo = Color(0xFFAFC2FD)        // [secondary-container] mastery fill start, idle segments
    val LapisBright = Color(0xFF334673)      // mic button gradient end
    val Mist = Color(0xFFC6C6CF)             // [outline-variant] canvas guide lines, grabber

    // Profile (Stitch: ALIF - Profile)
    val GoldDark = Color(0xFF8C6E2D)         // "Student sanctuary" eyebrow
    val Sand = Color(0xFFF4EFE6)             // warm icon tiles in settings rows
    val SandBorder = Color(0xFFE9E2D2)
    val Umber = Color(0xFF745B21)            // icon on a sand tile
    val Honey = Color(0xFFFFF8E6)            // "Rate ALIF" star tile
    val HoneyBorder = Color(0xFFF3E5BE)
    val Ochre = Color(0xFFA67E1F)            // star and "Review" on the rate row
    val CardHairline = Color(0xFFECE8DC)     // border of grouped settings cards
    val NightLapis = Color(0xFF0E1C3D)       // Sadaqah card gradient top
    val NightInk = Color(0xFF040C22)         // Sadaqah card gradient foot
    val GoldSoft = Color(0xFFE7D199)         // centre of the gold "Invite friends" button
    val GoldBadge = Color(0xFFE5C985)        // "Sadaqah Jariyah" badge text and dot

    /** Launch screen background. Must equal `alif_splash_background` (Android) and `LaunchBackground` (iOS). */
    val LaunchNavy = Color(0xFF18223D)

    // Translucent tokens (fixed alpha so screens never invent their own)
    val IvoryMuted = Ivory.copy(alpha = 0.75f)
    val IvoryFaint = Ivory.copy(alpha = 0.5f)
    val NightButton = StoneHighest.copy(alpha = 0.1f)
    val PaleIndigoSoft = PaleIndigo.copy(alpha = 0.5f)
    val PaleIndigoIcon = PaleIndigo.copy(alpha = 0.7f)
    val StoneSoft = Stone.copy(alpha = 0.8f)
    val StoneHighSoft = StoneHigh.copy(alpha = 0.6f)
    val IvoryTile = Ivory.copy(alpha = 0.7f)
    val WhiteFrosted = White.copy(alpha = 0.8f)
    val ParchmentFrosted = Parchment.copy(alpha = 0.92f)
    val DeepLapisVeil = DeepLapis.copy(alpha = 0.4f)
    val GoldGlow = Gold.copy(alpha = 0.22f)
    val GoldIndicator = Gold.copy(alpha = 0.18f)             // pill behind the selected bottom-bar tab
    val GoldRimInner = Gold.copy(alpha = 0.45f)
    val GoldStar = Gold.copy(alpha = 0.85f)
    val ArchNight = NightTop.copy(alpha = 0.45f)
    val SlateFaint = Slate.copy(alpha = 0.8f)
    val NightGlass = MidnightLapis.copy(alpha = 0.6f)        // round buttons on the lesson night sky
    val CaptionGlass = MidnightLapis.copy(alpha = 0.85f)     // Noor's caption card
    val NightVeil = NightTop.copy(alpha = 0.8f)              // vignette at the foot of the teacher arch
    val SkyIndigoFaint = SkyIndigo.copy(alpha = 0.25f)       // lesson step segments not reached yet
    val DeepLapisTrack = DeepLapis.copy(alpha = 0.6f)        // mastery track on the hero card
    val WhiteVeil = White.copy(alpha = 0.07f)                // translucent arch on the hero card
    val GoldHalo = GoldLight.copy(alpha = 0.15f)             // warm light behind a letter or the teacher
    val MicHalo = PaleIndigoDim.copy(alpha = 0.4f)           // pulsing ring around the mic
    val StoneHighestSoft = StoneHighest.copy(alpha = 0.8f)   // writing canvas border
    val PaleIndigoStrong = PaleIndigo.copy(alpha = 0.7f)     // "Show me" pill
    val GoldBorder = GoldLight.copy(alpha = 0.35f)           // rim of the Sadaqah card
    val GoldBadgeFill = Gold.copy(alpha = 0.15f)             // "Sadaqah Jariyah" badge
    val GoldBadgeRim = Gold.copy(alpha = 0.4f)
    val GoldArabicMuted = Gold.copy(alpha = 0.8f)            // صَدَقَةٌ جَارِيَة on the card
    // Offline Voice Setup (Stitch: ALIF - Offline Voice Setup)
    val RingTrack = Ivory.copy(alpha = 0.14f)                // empty part of the download ring
    val NightChip = White.copy(alpha = 0.10f)                // "Connected" chip and the card divider
    val NightPill = White.copy(alpha = 0.05f)                // Pause / Resume pill on the night card
    val WhiteSoft = White.copy(alpha = 0.7f)                 // MB line under the title on the night card
    val GoldFinial = Gold.copy(alpha = 0.3f)                 // outer diamond on top of the arch
    // Welcome (Stitch: ALIF - Welcome 1/3 … 3/3)
    val GoldWash = Color(0xFFF6EBCF)                         // [gold-glow] atmosphere band, feature icon tiles
    val CardOutline = Charcoal.copy(alpha = 0.1f)            // [ink/10] hairline around the verse card and feature rows
    val GoldHairline = GoldLight.copy(alpha = 0.5f)          // divider inside the verse card
    val PlaqueGlow = GoldPale.copy(alpha = 0.2f)             // warm light inside the welcome plaque
    val Transparent = Color.Transparent
}

/** Alphas for artwork drawn as a whole layer (watermarks, skylines, locked cards). */
object AlifAlpha {
    const val WATERMARK = 0.06f
    const val ARCH_PATTERN = 0.07f
    const val PLAQUE_ORNAMENT = 0.7f
    const val SKYLINE = 0.11f
    const val LOCKED = 0.75f
    const val DISABLED = 0.5f
    const val SPARKLE = 0.9f
    const val SPARKLE_DIM = 0.75f
}
