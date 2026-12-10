package com.shubxfocus.app.timer

enum class Phase { IDLE, RUNNING, PAUSED, FINISHED }

enum class SessionKind(val key: String) {
    FOCUS("focus"), SHORT_BREAK("short_break"), LONG_BREAK("long_break")
}

data class TimerConfig(
    val focusMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val pomodoro: Boolean = false,
    /** Long break after this many focus blocks (Pomodoro only). */
    val blocksBeforeLongBreak: Int = 4,
)

data class RunSummary(
    val focusedSeconds: Int,
    val focusBlocks: Int,
    val endedEarly: Boolean,
    val saveFailed: Boolean,
)

data class TimerState(
    val phase: Phase = Phase.IDLE,
    val kind: SessionKind = SessionKind.FOCUS,
    val plannedSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val pomodoro: Boolean = false,
    val blocksDone: Int = 0,
    val summary: RunSummary? = null,
)

/** Parses a whole number inside [range]; null if empty, not a number, or out of range. */
fun parseMinutes(text: String, range: IntRange): Int? =
    text.trim().toIntOrNull()?.takeIf { it in range }

/** What the user has typed/selected on the Focus screen, before validation. */
data class FocusConfigUi(
    /** 25, 45, 60, or 0 for custom. */
    val preset: Int = 25,
    val customText: String = "",
    val pomodoro: Boolean = false,
    val shortBreakText: String = "5",
    val longBreakText: String = "15",
    val profile: String = "study",
    val label: String = "",
) {
    /** Returns null when any visible field is invalid (the Start button stays disabled). */
    fun toConfig(): TimerConfig? {
        val focus = if (preset == 0) parseMinutes(customText, 1..240) else preset
        val shortBreak = if (pomodoro) parseMinutes(shortBreakText, 1..60) else 5
        val longBreak = if (pomodoro) parseMinutes(longBreakText, 1..120) else 15
        if (focus == null || shortBreak == null || longBreak == null) return null
        return TimerConfig(focus, shortBreak, longBreak, pomodoro)
    }
}
