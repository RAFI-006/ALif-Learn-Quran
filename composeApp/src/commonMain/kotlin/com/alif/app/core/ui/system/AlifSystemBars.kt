package com.alif.app.core.ui.system

import androidx.compose.runtime.Composable

/**
 * Colours the status-bar (and Android navigation-bar) icons for the current screen:
 * light icons on the dark night screens (splash, sign in), dark icons on the ivory screens.
 */
@Composable
expect fun AlifSystemBarsEffect(lightIcons: Boolean, lightNavIcons: Boolean = lightIcons)
