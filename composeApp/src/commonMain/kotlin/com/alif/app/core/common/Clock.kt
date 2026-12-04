package com.alif.app.core.common

/** Current time in epoch millis. Injected so sync and merge logic can be tested with fixed times. */
fun interface Clock {
    fun now(): Long
}
