package com.shubxfocus.app.timer

import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Keeps the process alive while a timer runs and shows the ongoing notification.
 * The timer itself lives in [TimerController]; this service only mirrors its state.
 */
@AndroidEntryPoint
class FocusTimerService : Service() {
    @Inject lateinit var controller: TimerController
    @Inject lateinit var notifier: FocusNotifier

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observer: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> controller.pause()
            ACTION_RESUME -> controller.resume()
            ACTION_END -> controller.end()
        }
        val notification = notifier.ongoing(controller.state.value)
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        if (observer == null) {
            observer = scope.launch { controller.state.collect { render(it) } }
        }
        return START_NOT_STICKY
    }

    private fun render(state: TimerState) {
        when (state.phase) {
            Phase.RUNNING -> {
                holdWakeLock(true)
                notify(state)
            }
            Phase.PAUSED -> {
                holdWakeLock(false)
                notify(state)
            }
            Phase.IDLE, Phase.FINISHED -> {
                holdWakeLock(false)
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    private fun notify(state: TimerState) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notifier.ongoing(state))
    }

    /** Keeps the CPU awake so the timer finishes on time with the screen off. Released on pause/stop. */
    private fun holdWakeLock(hold: Boolean) {
        if (hold) {
            if (wakeLock?.isHeld != true) {
                wakeLock = (getSystemService(POWER_SERVICE) as PowerManager)
                    .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "shubxfocus:timer")
                    .apply { acquire(MAX_WAKE_MS) }
            }
        } else {
            wakeLock?.takeIf { it.isHeld }?.release()
        }
    }

    override fun onDestroy() {
        holdWakeLock(false)
        observer?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PAUSE = "com.shubxfocus.app.PAUSE"
        const val ACTION_RESUME = "com.shubxfocus.app.RESUME"
        const val ACTION_END = "com.shubxfocus.app.END"
        const val NOTIFICATION_ID = 1
        private const val MAX_WAKE_MS = 4 * 60 * 60 * 1000L
    }
}
