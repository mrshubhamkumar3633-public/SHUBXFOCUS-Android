package com.shubxfocus.app.data

import android.util.Log
import androidx.annotation.StringRes
import com.shubxfocus.app.R
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data object Guest : AuthState
    data class SignedIn(val email: String?) : AuthState
}

sealed interface AuthResult {
    data object Success : AuthResult
    data object NeedsEmailConfirmation : AuthResult
    data class Error(@StringRes val message: Int) : AuthResult
}

@Singleton
class AuthRepository @Inject constructor(
    private val supabase: SupabaseProvider,
    private val settings: SettingsRepository,
) {
    private sealed interface Remote {
        data object Loading : Remote
        data object Out : Remote
        data class In(val email: String?) : Remote
    }

    private val remote: Flow<Remote> =
        supabase.client?.auth?.sessionStatus?.map { status ->
            when (status) {
                is SessionStatus.Authenticated -> Remote.In(status.session.user?.email)
                is SessionStatus.Initializing -> Remote.Loading
                // NotAuthenticated and any other state: treated as signed out.
                // (Offline refresh handling is refined in the Sync module.)
                else -> Remote.Out
            }
        } ?: flowOf(Remote.Out)

    val state: Flow<AuthState> = combine(settings.guestMode, remote) { guest, r ->
        when (r) {
            Remote.Loading -> AuthState.Loading
            is Remote.In -> AuthState.SignedIn(r.email)
            Remote.Out -> if (guest) AuthState.Guest else AuthState.SignedOut
        }
    }

    suspend fun signIn(email: String, password: String): AuthResult = call {
        auth().signInWith(Email) { this.email = email.trim(); this.password = password }
        AuthResult.Success
    }

    suspend fun signUp(email: String, password: String): AuthResult = call {
        val auth = auth()
        auth.signUpWith(Email) { this.email = email.trim(); this.password = password }
        if (auth.currentSessionOrNull() == null) AuthResult.NeedsEmailConfirmation else AuthResult.Success
    }

    suspend fun resetPassword(email: String): AuthResult = call {
        auth().resetPasswordForEmail(email.trim())
        AuthResult.Success
    }

    suspend fun signInWithGoogle(idToken: String, rawNonce: String): AuthResult = call {
        auth().signInWith(IDToken) {
            this.idToken = idToken
            this.provider = Google
            this.nonce = rawNonce
        }
        AuthResult.Success
    }

    suspend fun continueAsGuest() = settings.setGuestMode(true)

    /** Leaves guest mode so the login screen shows again. Local data is not touched. */
    suspend fun exitGuest() = settings.setGuestMode(false)

    suspend fun signOut() {
        try {
            supabase.client?.auth?.signOut()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "signOut failed: ${e.javaClass.simpleName}")
        }
    }

    private fun auth() = supabase.client!!.auth

    private suspend fun call(block: suspend () -> AuthResult): AuthResult {
        if (!supabase.isConfigured) return AuthResult.Error(R.string.auth_error_not_configured)
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Log only the exception type: never emails, passwords or tokens.
            Log.w(TAG, "auth call failed: ${e.javaClass.simpleName}")
            AuthResult.Error(R.string.auth_error_generic)
        }
    }

    private companion object { const val TAG = "AuthRepository" }
}
