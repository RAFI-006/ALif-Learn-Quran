package com.alif.app.core.ui.theme

import androidx.compose.ui.unit.dp

/**
 * The only sizes that must NOT scale with ScreenUtil: they have to match platform UI drawn outside
 * Compose. Everything else in screens uses `.w / .h / .r / .ssp`.
 */
object AlifDimens {
    /**
     * ALIF logo mark on the splash: the visible 116 × 148 dp centre of the 288 dp Android 12+ splash icon
     * (`splash_logo`) and of the iOS `LaunchLogo`, so the hand-off from the system splash doesn't jump.
     */
    val LaunchLogoWidth = 116.dp
    val LaunchLogoHeight = 148.dp
}
