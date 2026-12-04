package com.alif.app.core.ui.system

import androidx.compose.runtime.Composable

/** iOS has no system Back for the root tabs; the tab bar is the only way to switch. */
@Suppress("UNUSED_PARAMETER")
@Composable
actual fun AlifBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit
