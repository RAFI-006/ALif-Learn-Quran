package com.alif.app.core.data.mapper

import dev.gitlive.firebase.firestore.Timestamp

private const val MILLIS_PER_SECOND = 1000L
private const val NANOS_PER_MILLI = 1_000_000

/** Room keeps epoch millis (UTC); Firestore keeps `Timestamp` (schema §2). */
fun Long.toTimestamp(): Timestamp =
    Timestamp(floorDiv(MILLIS_PER_SECOND), (mod(MILLIS_PER_SECOND) * NANOS_PER_MILLI).toInt())

fun Long?.toTimestampOrNull(): Timestamp? = this?.toTimestamp()

fun Timestamp.toMillis(): Long = seconds * MILLIS_PER_SECOND + nanoseconds / NANOS_PER_MILLI

fun Timestamp?.toMillisOrNull(): Long? = this?.toMillis()
