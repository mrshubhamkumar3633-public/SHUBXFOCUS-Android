package com.shubxfocus.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubxfocus.app.data.AuthRepository
import com.shubxfocus.app.data.AuthState
import com.shubxfocus.app.data.SettingsRepository
import com.shubxfocus.app.ui.theme.AppThemeType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settings: SettingsRepository,
    authRepo: AuthRepository,
) : ViewModel() {

    val theme: StateFlow<AppThemeType> =
        settings.theme.stateIn(viewModelScope, SharingStarted.Eagerly, AppThemeType.DARK)

    /** Loading until the saved session has been checked; the splash screen waits for this. */
    val auth: StateFlow<AuthState> =
        authRepo.state.stateIn(viewModelScope, SharingStarted.Eagerly, AuthState.Loading)

    fun setTheme(type: AppThemeType) {
        viewModelScope.launch { settings.setTheme(type) }
    }
}
