package com.alif.app.feature.lesson.domain

/**
 * "About N min left" from the average speed since [startedAtMs] / [startBytes]. `null` until the speed is
 * known (a couple of seconds in); `0` means less than a minute.
 */
fun minutesLeft(startedAtMs: Long, startBytes: Long, nowMs: Long, bytesDone: Long, bytesTotal: Long): Int? {
    val elapsed = nowMs - startedAtMs
    val gained = bytesDone - startBytes
    if (elapsed < MIN_SAMPLE_MS || gained <= 0) return null
    val secondsLeft = (bytesTotal - bytesDone).coerceAtLeast(0) * elapsed / gained / MS_PER_SECOND
    return if (secondsLeft < SECONDS_PER_MINUTE) 0 else ((secondsLeft + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE).toInt()
}

private const val MIN_SAMPLE_MS = 2_000L
private const val MS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L
