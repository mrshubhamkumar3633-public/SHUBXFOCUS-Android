package com.shubxfocus.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubxfocus.app.data.DayStats
import com.shubxfocus.app.data.FocusRepository
import com.shubxfocus.app.data.SettingsRepository
import com.shubxfocus.app.data.StatsRepository
import com.shubxfocus.app.data.TimerDesign
import com.shubxfocus.app.data.db.FocusSessionEntity
import com.shubxfocus.app.timer.FocusConfigUi
import com.shubxfocus.app.timer.TimerController
import com.shubxfocus.app.timer.TimerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val controller: TimerController,
    private val repo: FocusRepository,
    private val settings: SettingsRepository,
    statsRepo: StatsRepository,
) : ViewModel() {

    val timer: StateFlow<TimerState> = controller.state

    private val _config = MutableStateFlow(FocusConfigUi())
    val config: StateFlow<FocusConfigUi> = _config.asStateFlow()

    val design: StateFlow<TimerDesign> =
        settings.timerDesign.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TimerDesign.CIRCULAR)

    val stats: StateFlow<DayStats> =
        statsRepo.stats.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DayStats())

    val sessions: StateFlow<List<FocusSessionEntity>> =
        repo.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun edit(block: (FocusConfigUi) -> FocusConfigUi) = _config.update(block)

    fun start() {
        val c = _config.value
        val cfg = c.toConfig() ?: return
        controller.start(cfg, c.profile, c.label)
    }

    fun pause() = controller.pause()
    fun resume() = controller.resume()
    fun reset() = controller.reset()
    fun end() = controller.end()
    fun dismissSummary() = controller.dismissSummary()

    fun setDesign(d: TimerDesign) { viewModelScope.launch { settings.setTimerDesign(d) } }
    fun setGoal(minutes: Int) { viewModelScope.launch { settings.setDailyGoalMinutes(minutes) } }
    fun deleteSession(id: String) { viewModelScope.launch { repo.delete(id) } }
}
