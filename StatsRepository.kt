package com.shubxfocus.app.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

data class DayStats(
    val todaySeconds: Int = 0,
    val goalMinutes: Int = 120,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
)

/** Live stats computed from the real saved sessions. Nothing here is mock data. */
@Singleton
class StatsRepository @Inject constructor(
    focusRepo: FocusRepository,
    settings: SettingsRepository,
) {
    // Re-evaluates every minute so the numbers roll over correctly at midnight.
    private val minuteTick: Flow<Unit> = flow { while (true) { emit(Unit); delay(60_000) } }

    val stats: Flow<DayStats> =
        combine(focusRepo.observeAll(), settings.dailyGoalMinutes, minuteTick) { sessions, goal, _ ->
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val byDay = StatsCalculator.focusSecondsByDay(sessions, zone)
            val todaySeconds = byDay[today] ?: 0
            DayStats(
                todaySeconds = todaySeconds,
                goalMinutes = goal,
                score = StatsCalculator.focusScore(todaySeconds, goal),
                streak = StatsCalculator.currentStreak(byDay, today),
                bestStreak = StatsCalculator.bestStreak(byDay),
            )
        }
}
