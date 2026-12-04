package com.alif.app.app

import androidx.compose.runtime.Composable
import com.alif.app.core.navigation.AlifNavHost
import com.alif.app.core.ui.theme.AlifTheme

/** App root (Android + iOS): theme with ScreenUtil, then navigation. The splash decides where to go. */
@Composable
fun App() {
    AlifTheme { AlifNavHost() }
}
