package com.alif.app.core.platform

import android.content.Context
import android.os.Build

fun androidDeviceInfo(context: Context) = DeviceInfo(
    appVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty(),
    platform = DeviceInfo.PLATFORM_ANDROID,
    deviceModel = Build.MODEL,
    osVersion = Build.VERSION.RELEASE,
)
