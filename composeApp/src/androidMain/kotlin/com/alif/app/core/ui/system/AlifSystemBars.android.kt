package com.alif.app.core.ui.system

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
actual fun AlifSystemBarsEffect(lightIcons: Boolean, lightNavIcons: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect { view.applySystemBarIcons(lightIcons, lightNavIcons) }
}

private fun View.applySystemBarIcons(lightIcons: Boolean, lightNavIcons: Boolean) {
    val window = context.findActivity()?.window ?: return
    WindowCompat.getInsetsController(window, this).apply {
        isAppearanceLightStatusBars = !lightIcons
        isAppearanceLightNavigationBars = !lightNavIcons
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
