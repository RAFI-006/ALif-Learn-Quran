package com.alif.app.core.platform

/** App/device facts stamped on attempts and the profile (schema §3.1, §3.2). Provided by the platform module. */
data class DeviceInfo(
    val appVersion: String,
    val platform: String,
    val deviceModel: String?,
    val osVersion: String?,
) {
    companion object {
        const val PLATFORM_ANDROID = "android"
        const val PLATFORM_IOS = "ios"
    }
}
