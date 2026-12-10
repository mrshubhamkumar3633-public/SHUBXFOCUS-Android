package com.shubxfocus.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubxfocus.app.data.DayStats
import com.shubxfocus.app.data.StatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(statsRepo: StatsRepository) : ViewModel() {
    val stats: StateFlow<DayStats> =
        statsRepo.stats.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DayStats())
}
