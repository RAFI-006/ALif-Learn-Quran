package com.alif.app

import androidx.compose.ui.window.ComposeUIViewController
import com.alif.app.app.App
import com.alif.app.core.di.initKoin

/** Called from Swift (iosApp/ContentView.swift). Koin is started once, here. */
fun MainViewController() = ComposeUIViewController(configure = { initKoin() }) { App() }
