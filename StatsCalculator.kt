package com.shubxfocus.app.data

import com.shubxfocus.app.data.db.FocusSessionEntity
import com.shubxfocus.app.timer.SessionKind
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Pure functions (unit-tested) that turn saved sessions into the numbers shown in the app.
 *
 * Focus score = today's focus time / daily goal, capped at 100.
 * A day counts for the streak when it has at least [STREAK_MIN_SECONDS] of focus.
 */
object StatsCalculator {
    const val STREAK_MIN_SECONDS = 10 * 60

    fun focusSecondsByDay(sessions: List<FocusSessionEntity>, zone: ZoneId): Map<LocalDate, Int> =
        sessions
            .filter { it.kind == SessionKind.FOCUS.key && it.deletedAt == null }
            .groupBy { Instant.ofEpochMilli(it.startedAt).atZone(zone).toLocalDate() }
            .mapValues { (_, list) -> list.sumOf { it.focusedSeconds } }

    fun focusScore(todaySeconds: Int, goalMinutes: Int): Int {
        if (goalMinutes <= 0) return 0
        val pct = todaySeconds * 100L / (goalMinutes * 60L)
        return pct.coerceIn(0L, 100L).toInt()
    }

    /** Days in a row ending today. Today not yet qualifying does not break the streak. */
    fun currentStreak(byDay: Map<LocalDate, Int>, today: LocalDate): Int {
        fun ok(d: LocalDate) = (byDay[d] ?: 0) >= STREAK_MIN_SECONDS
        var day = if (ok(today)) today else today.minusDays(1)
        var count = 0
        while (ok(day)) { count++; day = day.minusDays(1) }
        return count
    }

    fun bestStreak(byDay: Map<LocalDate, Int>): Int {
        val days = byDay.filterValues { it >= STREAK_MIN_SECONDS }.keys.sorted()
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in days) {
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        return best
    }
}
