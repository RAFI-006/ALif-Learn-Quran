package com.alif.app.core.platform

/** Network and disk checks before a big download. An interface so tests can fake them. */
interface DownloadConditions {
    fun hasNetwork(): Boolean
    fun isOnUnmeteredNetwork(): Boolean
    fun freeBytes(path: String): Long
}

/** The real checks (expect/actual in `Platform.kt`). */
class PlatformDownloadConditions : DownloadConditions {
    override fun hasNetwork(): Boolean = isOnline()
    override fun isOnUnmeteredNetwork(): Boolean = isUnmeteredNetwork()
    override fun freeBytes(path: String): Long = freeSpaceBytes(path)
}
