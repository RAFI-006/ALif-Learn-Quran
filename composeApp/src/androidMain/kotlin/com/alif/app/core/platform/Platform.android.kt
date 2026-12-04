package com.alif.app.core.platform

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.StatFs
import com.alif.app.platform.AndroidContextHolder
import java.io.File

actual fun appFilesDir(): String = AndroidContextHolder.context.filesDir.absolutePath

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

private const val MODELS_FOLDER = "models"

/** App-specific external storage (no permission needed), e.g. `/sdcard/Android/data/<app>/files/models`. */
actual fun modelsDir(): String = with(AndroidContextHolder.context) {
    (getExternalFilesDir(MODELS_FOLDER) ?: filesDir.resolve(MODELS_FOLDER)).absolutePath
}

/** [path] may not exist yet (first download): measure the nearest folder that does. */
actual fun freeSpaceBytes(path: String): Long {
    val existing = generateSequence(File(path)) { it.parentFile }.firstOrNull(File::exists) ?: return 0L
    return StatFs(existing.absolutePath).availableBytes
}

actual fun isOnline(): Boolean = activeCapabilities()?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

actual fun isUnmeteredNetwork(): Boolean = activeCapabilities()?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true

private fun activeCapabilities(): NetworkCapabilities? {
    val manager = AndroidContextHolder.context.getSystemService(ConnectivityManager::class.java) ?: return null
    return manager.getNetworkCapabilities(manager.activeNetwork)
}
