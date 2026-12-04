package com.alif.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.alif.app.core.ui.responsive.ProvideScreenUtil

private val LightColors = lightColorScheme(
    primary = AlifColors.MidnightLapis,
    onPrimary = AlifColors.Ivory,
    secondary = AlifColors.Lapis,
    onSecondary = AlifColors.Ivory,
    tertiary = AlifColors.Gold,
    background = AlifColors.Ivory,
    onBackground = AlifColors.Ink,
    surface = AlifColors.White,
    onSurface = AlifColors.Ink,
    surfaceVariant = AlifColors.Sunken,
    onSurfaceVariant = AlifColors.Muted,
    outline = AlifColors.Hairline,
    error = AlifColors.Error,
)

/**
 * Root theme. Provides ScreenUtil first (so `.w / .h / .r / .ssp` work everywhere below), then the
 * Material theme with the screen-scaled type scale. Dark mode: TODO once the dark palette is designed (brief).
 */
@Composable
fun AlifTheme(content: @Composable () -> Unit) {
    ProvideScreenUtil {
        MaterialTheme(colorScheme = LightColors, typography = rememberAlifTypography(), content = content)
    }
}
