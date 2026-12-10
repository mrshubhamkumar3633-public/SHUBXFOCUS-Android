package com.shubxfocus.app.ui.auth

import android.content.Context
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubxfocus.app.BuildConfig
import com.shubxfocus.app.R
import com.shubxfocus.app.data.AuthResult
import com.shubxfocus.app.data.AuthRepository
import com.shubxfocus.app.data.AuthValidator
import com.shubxfocus.app.data.GoogleResult
import com.shubxfocus.app.data.GoogleSignInHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isSignUp: Boolean = false,
    val showPassword: Boolean = false,
    val loading: Boolean = false,
    @StringRes val error: Int? = null,
    @StringRes val info: Int? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: AuthRepository,
) : ViewModel() {
    private val google = GoogleSignInHelper()
    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    fun onEmail(v: String) = _ui.update { it.copy(email = v, error = null, info = null) }
    fun onPassword(v: String) = _ui.update { it.copy(password = v, error = null, info = null) }
    fun toggleShowPassword() = _ui.update { it.copy(showPassword = !it.showPassword) }
    fun toggleMode() = _ui.update { it.copy(isSignUp = !it.isSignUp, error = null, info = null) }

    fun submit() {
        val s = _ui.value
        if (s.loading) return
        if (!AuthValidator.isValidEmail(s.email)) return fail(R.string.auth_error_email)
        if (!AuthValidator.isValidPassword(s.password)) return fail(R.string.auth_error_password)
        run { if (s.isSignUp) repo.signUp(s.email, s.password) else repo.signIn(s.email, s.password) }
    }

    fun forgotPassword() {
        val s = _ui.value
        if (s.loading) return
        if (!AuthValidator.isValidEmail(s.email)) return fail(R.string.auth_error_email)
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null, info = null) }
            val r = repo.resetPassword(s.email)
            _ui.update {
                when (r) {
                    is AuthResult.Error -> it.copy(loading = false, error = r.message)
                    else -> it.copy(loading = false, info = R.string.auth_info_reset)
                }
            }
        }
    }

    fun googleSignIn(context: Context) {
        if (_ui.value.loading) return
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) return fail(R.string.auth_error_google_unavailable)
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null, info = null) }
            when (val g = google.getIdToken(context, BuildConfig.GOOGLE_WEB_CLIENT_ID)) {
                GoogleResult.Cancelled -> _ui.update { it.copy(loading = false) }
                GoogleResult.Failed -> _ui.update { it.copy(loading = false, error = R.string.auth_error_google_failed) }
                is GoogleResult.Token -> handle(repo.signInWithGoogle(g.idToken, g.rawNonce))
            }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch { repo.continueAsGuest() }
    }

    private fun fail(@StringRes message: Int) = _ui.update { it.copy(error = message, info = null) }

    private fun run(block: suspend () -> AuthResult) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null, info = null) }
            handle(block())
        }
    }

    private fun handle(r: AuthResult) = _ui.update {
        when (r) {
            // On success the session flow switches the app to the main screen automatically.
            AuthResult.Success -> it.copy(loading = false, password = "")
            AuthResult.NeedsEmailConfirmation ->
                it.copy(loading = false, password = "", isSignUp = false, info = R.string.auth_info_confirm)
            is AuthResult.Error -> it.copy(loading = false, error = r.message)
        }
    }
}
