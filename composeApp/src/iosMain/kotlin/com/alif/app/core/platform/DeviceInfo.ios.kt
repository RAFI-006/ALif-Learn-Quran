package com.alif.app.core.platform

import platform.Foundation.NSBundle
import platform.UIKit.UIDevice

private const val VERSION_KEY = "CFBundleShortVersionString"

fun iosDeviceInfo() = DeviceInfo(
    appVersion = NSBundle.mainBundle.objectForInfoDictionaryKey(VERSION_KEY) as? String ?: "",
    platform = DeviceInfo.PLATFORM_IOS,
    deviceModel = UIDevice.currentDevice.model,
    osVersion = UIDevice.currentDevice.systemVersion,
)
