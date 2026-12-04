package com.alif.app.feature.chapter.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class PracticeStreakTest {
    private val today = 20_000L

    @Test fun noPracticeNoStreak() = assertEquals(0, practiceStreak(emptySet(), today))

    @Test fun practisedTodayOnly() = assertEquals(1, practiceStreak(setOf(today), today))

    @Test fun consecutiveDaysAddUp() = assertEquals(3, practiceStreak(setOf(today, today - 1, today - 2), today))

    @Test fun streakStaysAliveUntilTheEndOfToday() = assertEquals(2, practiceStreak(setOf(today - 1, today - 2), today))

    @Test fun aMissedDayBreaksIt() = assertEquals(1, practiceStreak(setOf(today, today - 2, today - 3), today))

    @Test fun lastPractiseTwoDaysAgoMeansNoStreak() = assertEquals(0, practiceStreak(setOf(today - 2), today))
}
