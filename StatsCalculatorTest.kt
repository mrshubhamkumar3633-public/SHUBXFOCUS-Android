package com.shubxfocus.app

import com.shubxfocus.app.data.StatsCalculator
import com.shubxfocus.app.data.db.FocusSessionEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class StatsCalculatorTest {
    private val zone = ZoneId.of("UTC")
    private val today = LocalDate.of(2026, 3, 10)

    private fun session(day: LocalDate, seconds: Int, kind: String = "focus", deleted: Boolean = false) =
        FocusSessionEntity(
            id = "$day-$seconds-$kind", kind = kind, profile = "study", label = null,
            startedAt = day.atTime(12, 0).atZone(zone).toInstant().toEpochMilli(), endedAt = null,
            plannedSeconds = seconds, focusedSeconds = seconds, completed = true,
            createdAt = 0, updatedAt = 0, deletedAt = if (deleted) 1L else null,
        )

    @Test fun groupsFocusByDayAndIgnoresBreaksAndDeleted() {
        val list = listOf(
            session(today, 600), session(today, 300),
            session(today, 300, kind = "short_break"),
            session(today, 900, deleted = true),
        )
        assertEquals(900, StatsCalculator.focusSecondsByDay(list, zone)[today])
    }

    @Test fun scoreIsCappedAndHandlesBadGoal() {
        assertEquals(50, StatsCalculator.focusScore(3600, 120))
        assertEquals(100, StatsCalculator.focusScore(99999, 120))
        assertEquals(0, StatsCalculator.focusScore(100, 0))
        assertEquals(0, StatsCalculator.focusScore(0, 120))
    }

    @Test fun streakCountsConsecutiveDaysEndingToday() {
        val by = mapOf(today to 700, today.minusDays(1) to 900, today.minusDays(2) to 600)
        assertEquals(3, StatsCalculator.currentStreak(by, today))
    }

    @Test fun streakSurvivesIfTodayNotDoneYet() {
        val by = mapOf(today.minusDays(1) to 900, today.minusDays(2) to 900)
        assertEquals(2, StatsCalculator.currentStreak(by, today))
    }

    @Test fun gapBreaksStreak() {
        val by = mapOf(today to 700, today.minusDays(2) to 900)
        assertEquals(1, StatsCalculator.currentStreak(by, today))
    }

    @Test fun shortDaysDoNotCount() {
        val by = mapOf(today to 599)
        assertEquals(0, StatsCalculator.currentStreak(by, today))
    }

    @Test fun bestStreakFindsLongestRun() {
        val by = mapOf(
            today to 700, today.minusDays(1) to 700,
            today.minusDays(5) to 700, today.minusDays(6) to 700, today.minusDays(7) to 700,
        )
        assertEquals(3, StatsCalculator.bestStreak(by))
        assertEquals(0, StatsCalculator.bestStreak(emptyMap()))
    }
}
