package com.shubxfocus.app

import com.shubxfocus.app.timer.FocusConfigUi
import com.shubxfocus.app.timer.parseMinutes
import com.shubxfocus.app.util.formatClock
import com.shubxfocus.app.util.formatDurationShort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TimerModelsTest {
    @Test fun parseMinutesChecksRange() {
        assertEquals(25, parseMinutes(" 25 ", 1..240))
        assertNull(parseMinutes("", 1..240))
        assertNull(parseMinutes("0", 1..240))
        assertNull(parseMinutes("241", 1..240))
        assertNull(parseMinutes("abc", 1..240))
    }

    @Test fun presetNeedsNoText() {
        assertEquals(45, FocusConfigUi(preset = 45).toConfig()?.focusMinutes)
    }

    @Test fun customNeedsValidMinutes() {
        assertNull(FocusConfigUi(preset = 0, customText = "").toConfig())
        assertEquals(50, FocusConfigUi(preset = 0, customText = "50").toConfig()?.focusMinutes)
    }

    @Test fun pomodoroBreaksAreValidated() {
        assertNull(FocusConfigUi(pomodoro = true, shortBreakText = "0").toConfig())
        assertNotNull(FocusConfigUi(pomodoro = true, shortBreakText = "5", longBreakText = "20").toConfig())
        // Break fields are ignored when Pomodoro is off.
        assertNotNull(FocusConfigUi(pomodoro = false, shortBreakText = "").toConfig())
    }

    @Test fun clockFormat() {
        assertEquals("25:00", formatClock(1500))
        assertEquals("00:00", formatClock(-5))
        assertEquals("1:02:05", formatClock(3725))
    }

    @Test fun durationFormat() {
        assertEquals("2m", formatDurationShort(125))
        assertEquals("1h 05m", formatDurationShort(3900))
        assertEquals("0m", formatDurationShort(30))
    }
}
