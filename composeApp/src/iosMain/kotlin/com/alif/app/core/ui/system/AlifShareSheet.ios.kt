package com.alif.app.core.ui.system

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.popoverPresentationController

@Composable
actual fun rememberAlifShareSheet(): (text: String) -> Unit = remember { ::shareText }

private fun shareText(text: String) {
    val presenter = topViewController() ?: return
    val sheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
    sheet.popoverPresentationController?.sourceView = presenter.view
    presenter.presentViewController(sheet, animated = true, completion = null)
}

/** The screen on top (a sheet must be presented from the front-most controller). */
private fun topViewController(): UIViewController? {
    var top = keyWindow()?.rootViewController
    while (top?.presentedViewController != null) top = top.presentedViewController
    return top
}

private fun keyWindow(): UIWindow? =
    UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }
        .firstOrNull { it.isKeyWindow() }
