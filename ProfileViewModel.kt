package com.shubxfocus.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubxfocus.app.data.AuthRepository
import com.shubxfocus.app.data.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repo: AuthRepository,
) : ViewModel() {
    val auth: StateFlow<AuthState> =
        repo.state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthState.Loading)

    fun signOut() { viewModelScope.launch { repo.signOut() } }
    fun exitGuest() { viewModelScope.launch { repo.exitGuest() } }
}
