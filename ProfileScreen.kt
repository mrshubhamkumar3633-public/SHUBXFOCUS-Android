package com.shubxfocus.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shubxfocus.app.R
import com.shubxfocus.app.data.AuthState
import com.shubxfocus.app.ui.components.GlassCard

/** Account status + sign out. Profile editing, stats and devices come in later modules. */
@Composable
fun ProfileScreen(vm: ProfileViewModel = hiltViewModel()) {
    val auth by vm.auth.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        GlassCard(Modifier.fillMaxWidth()) {
            when (val a = auth) {
                is AuthState.SignedIn -> {
                    Text(
                        stringResource(R.string.profile_signed_in_as, a.email ?: stringResource(R.string.profile_no_email)),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = vm::signOut, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Text(stringResource(R.string.profile_signout))
                    }
                }
                AuthState.Guest -> {
                    Text(stringResource(R.string.profile_guest), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = vm::exitGuest, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Text(stringResource(R.string.profile_exit_guest))
                    }
                }
                else -> Unit
            }
        }
    }
}
