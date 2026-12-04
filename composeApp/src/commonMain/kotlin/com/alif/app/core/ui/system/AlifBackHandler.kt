package com.alif.app.core.ui.system

import androidx.compose.runtime.Composable

/** Handles the system Back while [enabled] (Android Back button / gesture). iOS has no system Back: no-op there. */
@Composable
expect fun AlifBackHandler(enabled: Boolean, onBack: () -> Unit)
