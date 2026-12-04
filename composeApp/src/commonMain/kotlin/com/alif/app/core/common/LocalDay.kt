package com.alif.app.core.common

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** The learner's calendar day (days since 1970-01-01, in their time zone) for an epoch-millis time. */
@OptIn(ExperimentalTime::class)
fun Long.toLocalEpochDay(zone: TimeZone = TimeZone.currentSystemDefault()): Long =
    Instant.fromEpochMilliseconds(this).toLocalDateTime(zone).date.toEpochDays()
