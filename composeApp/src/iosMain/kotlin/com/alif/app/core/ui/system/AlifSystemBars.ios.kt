package com.alif.app.core.ui.system

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

/** [lightNavIcons] is unused: the iOS home indicator adapts to what is behind it. */
@Suppress("UNUSED_PARAMETER")
@Composable
actual fun AlifSystemBarsEffect(lightIcons: Boolean, lightNavIcons: Boolean) {
    SideEffect { applyWindowStyle(lightIcons) }
}

/**
 * The status bar uses UIStatusBarStyleDefault, which follows the window's light/dark style. Forcing the
 * style per screen gives light icons on the night screens and dark icons on ivory — even in system dark mode.
 */
private fun applyWindowStyle(lightIcons: Boolean) {
    val style = if (lightIcons) UIUserInterfaceStyle.UIUserInterfaceStyleDark else UIUserInterfaceStyle.UIUserInterfaceStyleLight
    appWindows().forEach { window ->
        window.overrideUserInterfaceStyle = style
        window.rootViewController?.setNeedsStatusBarAppearanceUpdate()
    }
}

private fun appWindows(): List<UIWindow> =
    UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }
