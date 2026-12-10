package com.shubxfocus.app.timer

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.shubxfocus.app.R
import com.shubxfocus.app.util.formatClock
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusNotifier @Inject constructor(@ApplicationContext private val context: Context) {

    fun ensureChannels() {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_TIMER, context.getString(R.string.notif_channel_timer), NotificationManager.IMPORTANCE_LOW)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_DONE, context.getString(R.string.notif_channel_done), NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    /** The ongoing notification shown while a timer runs (also required for the foreground service). */
    fun ongoing(state: TimerState): Notification {
        val time = formatClock(state.remainingSeconds)
        val paused = state.phase == Phase.PAUSED
        val builder = NotificationCompat.Builder(context, CHANNEL_TIMER)
            .setSmallIcon(R.drawable.ic_stat_focus)
            .setContentTitle(context.getString(kindLabel(state.kind)))
            .setContentText(context.getString(if (paused) R.string.notif_paused else R.string.notif_remaining, time))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(openAppIntent())
        if (paused) builder.addAction(0, context.getString(R.string.btn_resume), serviceIntent(FocusTimerService.ACTION_RESUME, 1))
        else builder.addAction(0, context.getString(R.string.btn_pause), serviceIntent(FocusTimerService.ACTION_PAUSE, 2))
        builder.addAction(0, context.getString(R.string.btn_end), serviceIntent(FocusTimerService.ACTION_END, 3))
        return builder.build()
    }

    /** Sound + notification when a focus block or break finishes (only if notifications are allowed). */
    @SuppressLint("MissingPermission")
    fun segmentDone(kind: SessionKind) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        val text = if (kind == SessionKind.FOCUS) R.string.notif_done_focus else R.string.notif_done_break
        val n = NotificationCompat.Builder(context, CHANNEL_DONE)
            .setSmallIcon(R.drawable.ic_stat_focus)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(context.getString(text))
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .build()
        nm.notify(DONE_ID, n)
    }

    private fun kindLabel(kind: SessionKind) = when (kind) {
        SessionKind.FOCUS -> R.string.kind_focus
        SessionKind.SHORT_BREAK -> R.string.kind_short_break
        SessionKind.LONG_BREAK -> R.string.kind_long_break
    }

    private fun openAppIntent(): PendingIntent {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: Intent()
        return PendingIntent.getActivity(context, 0, launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun serviceIntent(action: String, code: Int): PendingIntent {
        val i = Intent(context, FocusTimerService::class.java).setAction(action)
        return PendingIntent.getService(context, code, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    companion object {
        const val CHANNEL_TIMER = "focus_timer"
        const val CHANNEL_DONE = "focus_done"
        const val DONE_ID = 2
    }
}
