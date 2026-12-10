package com.shubxfocus.app.timer

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import com.shubxfocus.app.data.FocusRepository
import com.shubxfocus.app.data.db.FocusSessionEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The single source of truth for the running timer. Time is measured with the monotonic
 * clock (elapsedRealtime), so it stays correct even if the phone sleeps or the user
 * changes the system clock. Everything runs on the main thread; [lock] serialises
 * the operations that save to the database.
 */
@Singleton
class TimerController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: FocusRepository,
    private val notifier: FocusNotifier,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val lock = Mutex()
    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var ticker: Job? = null
    private var config = TimerConfig()
    private var profile = "study"
    private var label: String? = null

    private var segStartWall = 0L
    private var segStartMono = 0L
    private var accumulatedMs = 0L

    private var runFocusSeconds = 0
    private var runBlocks = 0
    private var blocksSinceLong = 0
    private var saveFailed = false

    fun start(config: TimerConfig, profile: String, label: String?) {
        val phase = _state.value.phase
        if (phase == Phase.RUNNING || phase == Phase.PAUSED) return
        this.config = config
        this.profile = profile
        this.label = label?.trim()?.take(120)?.takeIf { it.isNotEmpty() }
        runFocusSeconds = 0; runBlocks = 0; blocksSinceLong = 0; saveFailed = false
        beginSegment(SessionKind.FOCUS)
        ContextCompat.startForegroundService(context, Intent(context, FocusTimerService::class.java))
        ticker?.cancel()
        ticker = scope.launch {
            while (isActive) { delay(250); tick() }
        }
    }

    fun pause() {
        if (_state.value.phase != Phase.RUNNING) return
        accumulatedMs += SystemClock.elapsedRealtime() - segStartMono
        _state.update { it.copy(phase = Phase.PAUSED) }
    }

    fun resume() {
        if (_state.value.phase != Phase.PAUSED) return
        segStartMono = SystemClock.elapsedRealtime()
        _state.update { it.copy(phase = Phase.RUNNING) }
    }

    /** Discards the current block (nothing saved for it) and returns to the setup screen. */
    fun reset() {
        scope.launch {
            lock.withLock {
                val p = _state.value.phase
                if (p != Phase.RUNNING && p != Phase.PAUSED) return@withLock
                ticker?.cancel()
                _state.value = TimerState()
            }
        }
    }

    /** Ends early. Focus time of at least [MIN_SAVE_SECONDS] is saved; then the summary shows. */
    fun end() {
        scope.launch {
            lock.withLock {
                val s = _state.value
                if (s.phase != Phase.RUNNING && s.phase != Phase.PAUSED) return@withLock
                if (s.kind == SessionKind.FOCUS) {
                    val spent = elapsedSeconds()
                    if (spent >= MIN_SAVE_SECONDS) {
                        persist(s.kind, s.plannedSeconds, spent, completed = false)
                        runFocusSeconds += spent
                    }
                }
                finishRun(endedEarly = true)
            }
        }
    }

    fun dismissSummary() {
        if (_state.value.phase == Phase.FINISHED) _state.value = TimerState()
    }

    // ---------- internals ----------

    private fun beginSegment(kind: SessionKind) {
        val planned = when (kind) {
            SessionKind.FOCUS -> config.focusMinutes
            SessionKind.SHORT_BREAK -> config.shortBreakMinutes
            SessionKind.LONG_BREAK -> config.longBreakMinutes
        } * 60
        segStartWall = System.currentTimeMillis()
        segStartMono = SystemClock.elapsedRealtime()
        accumulatedMs = 0L
        _state.value = TimerState(
            phase = Phase.RUNNING, kind = kind, plannedSeconds = planned, remainingSeconds = planned,
            pomodoro = config.pomodoro, blocksDone = runBlocks,
        )
    }

    private suspend fun tick() {
        val s = _state.value
        if (s.phase != Phase.RUNNING) return
        val elapsedMs = accumulatedMs + (SystemClock.elapsedRealtime() - segStartMono)
        val plannedMs = s.plannedSeconds * 1000L
        if (elapsedMs >= plannedMs) {
            completeSegment()
            return
        }
        val remaining = ((plannedMs - elapsedMs + 999) / 1000).toInt()
        if (remaining != s.remainingSeconds) _state.update { it.copy(remainingSeconds = remaining) }
    }

    private suspend fun completeSegment() {
        lock.withLock {
            val s = _state.value
            if (s.phase != Phase.RUNNING) return@withLock
            persist(s.kind, s.plannedSeconds, s.plannedSeconds, completed = true)
            if (s.kind == SessionKind.FOCUS) {
                runFocusSeconds += s.plannedSeconds
                runBlocks++
                blocksSinceLong++
            }
            notifier.segmentDone(s.kind)
            if (config.pomodoro) {
                val next = when {
                    s.kind != SessionKind.FOCUS -> SessionKind.FOCUS
                    blocksSinceLong >= config.blocksBeforeLongBreak -> { blocksSinceLong = 0; SessionKind.LONG_BREAK }
                    else -> SessionKind.SHORT_BREAK
                }
                beginSegment(next)
            } else {
                finishRun(endedEarly = false)
            }
        }
    }

    private fun finishRun(endedEarly: Boolean) {
        ticker?.cancel()
        _state.value = TimerState(
            phase = Phase.FINISHED,
            summary = RunSummary(runFocusSeconds, runBlocks, endedEarly, saveFailed),
        )
    }

    private fun elapsedSeconds(): Int {
        val s = _state.value
        val running = if (s.phase == Phase.RUNNING) SystemClock.elapsedRealtime() - segStartMono else 0L
        return ((accumulatedMs + running) / 1000).toInt().coerceAtMost(s.plannedSeconds)
    }

    private suspend fun persist(kind: SessionKind, planned: Int, spent: Int, completed: Boolean) {
        val now = System.currentTimeMillis()
        try {
            repo.save(
                FocusSessionEntity(
                    id = UUID.randomUUID().toString(),
                    kind = kind.key, profile = profile, label = label,
                    startedAt = segStartWall, endedAt = now,
                    plannedSeconds = planned, focusedSeconds = spent, completed = completed,
                    createdAt = now, updatedAt = now, deletedAt = null,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            saveFailed = true
            Log.w(TAG, "saving session failed: ${e.javaClass.simpleName}")
        }
    }

    companion object {
        private const val TAG = "TimerController"
        /** Focus blocks shorter than this are discarded, not saved. */
        const val MIN_SAVE_SECONDS = 60
    }
}
