package com.shubxfocus.app.util

import java.util.Locale

/** 1500 -> "25:00", 3725 -> "1:02:05". */
fun formatClock(totalSeconds: Int): String {
    val s = totalSeconds.coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec)
    else String.format(Locale.ROOT, "%02d:%02d", m, sec)
}

/** 125 -> "2m", 3900 -> "1h 05m". */
fun formatDurationShort(totalSeconds: Int): String {
    val s = totalSeconds.coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    return if (h > 0) String.format(Locale.ROOT, "%dh %02dm", h, m) else "${m}m"
}
