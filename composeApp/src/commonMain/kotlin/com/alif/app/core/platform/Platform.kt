package com.alif.app.core.platform

/** Absolute path of the app's private files directory (model download, etc.). */
expect fun appFilesDir(): String

expect fun currentTimeMillis(): Long

/** Folder for a model copied onto the phone by hand (debug switch, see `ModelFiles`). */
expect fun modelsDir(): String

/** Bytes free on the volume that holds [path]. */
expect fun freeSpaceBytes(path: String): Long

/** Any working network right now (Wi-Fi, mobile data, ethernet). */
expect fun isOnline(): Boolean

/** On a network that isn't billed per MB (Wi-Fi / ethernet), so a big download needs no confirmation. */
expect fun isUnmeteredNetwork(): Boolean
