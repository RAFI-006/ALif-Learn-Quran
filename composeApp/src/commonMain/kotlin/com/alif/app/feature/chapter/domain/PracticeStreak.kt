package com.alif.app.feature.chapter.domain

/**
 * Consecutive days with at least one attempt, ending today. A streak stays alive until the end of
 * the day after the last practice, so a learner who hasn't practised yet today still sees it.
 * [days] and [today] are local epoch days.
 */
fun practiceStreak(days: Set<Long>, today: Long): Int {
    val last = if (today in days) today else today - 1
    var streak = 0
    while (last - streak in days) streak++
    return streak
}
