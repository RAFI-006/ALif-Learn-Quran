package com.alif.app.core.ui.system

import androidx.compose.runtime.Composable

/** The system share sheet (Android chooser, iOS activity sheet). Returns a function that shares plain text. */
@Composable
expect fun rememberAlifShareSheet(): (text: String) -> Unit
