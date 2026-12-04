package com.alif.app.core.platform

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDate
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSystemFreeSize
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.timeIntervalSince1970

@OptIn(ExperimentalForeignApi::class)
actual fun appFilesDir(): String {
    val url: NSURL? = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory, inDomain = NSUserDomainMask,
        appropriateForURL = null, create = true, error = null,
    )
    return requireNotNull(url?.path) { "No documents directory" }
}

actual fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun modelsDir(): String = "${appFilesDir()}/models"

/** [path] may not exist yet (first download): ask about the app's files folder, same volume. */
@OptIn(ExperimentalForeignApi::class)
actual fun freeSpaceBytes(path: String): Long {
    val target = if (NSFileManager.defaultManager.fileExistsAtPath(path)) path else appFilesDir()
    val attributes = NSFileManager.defaultManager.attributesOfFileSystemForPath(target, error = null)
    return (attributes?.get(NSFileSystemFreeSize) as? NSNumber)?.longLongValue ?: 0L
}

actual fun isOnline(): Boolean = NetworkPath.current().isOnline

actual fun isUnmeteredNetwork(): Boolean = NetworkPath.current().let { it.isOnline && !it.isExpensive }
