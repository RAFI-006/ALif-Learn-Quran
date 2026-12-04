package com.alif.app.core.ui.system

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
actual fun AlifBackHandler(enabled: Boolean, onBack: () -> Unit) = BackHandler(enabled, onBack)
