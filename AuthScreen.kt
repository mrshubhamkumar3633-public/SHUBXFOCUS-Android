package com.shubxfocus.app.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shubxfocus.app.R

@Composable
fun AuthScreen(vm: AuthViewModel = hiltViewModel()) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            stringResource(if (ui.isSignUp) R.string.auth_title_signup else R.string.auth_title_signin),
            style = MaterialTheme.typography.titleLarge,
        )

        OutlinedTextField(
            value = ui.email, onValueChange = vm::onEmail,
            label = { Text(stringResource(R.string.auth_email)) },
            singleLine = true, enabled = !ui.loading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = ui.password, onValueChange = vm::onPassword,
            label = { Text(stringResource(R.string.auth_password)) },
            singleLine = true, enabled = !ui.loading,
            visualTransformation = if (ui.showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            trailingIcon = {
                TextButton(onClick = vm::toggleShowPassword) {
                    Text(stringResource(if (ui.showPassword) R.string.auth_hide else R.string.auth_show))
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        ui.error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        ui.info?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium) }

        Button(
            onClick = vm::submit, enabled = !ui.loading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) {
            if (ui.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(stringResource(if (ui.isSignUp) R.string.auth_signup else R.string.auth_signin))
        }

        if (!ui.isSignUp) {
            TextButton(onClick = vm::forgotPassword, enabled = !ui.loading, modifier = Modifier.align(androidx.compose.ui.Alignment.End)) {
                Text(stringResource(R.string.auth_forgot))
            }
        }
        TextButton(onClick = vm::toggleMode, enabled = !ui.loading, modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(if (ui.isSignUp) R.string.auth_switch_to_signin else R.string.auth_switch_to_signup),
                textAlign = TextAlign.Center,
            )
        }

        Text(
            stringResource(R.string.auth_or), modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = { vm.googleSignIn(context) }, enabled = !ui.loading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) { Text(stringResource(R.string.auth_google)) }
        OutlinedButton(
            onClick = vm::continueAsGuest, enabled = !ui.loading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) { Text(stringResource(R.string.auth_guest)) }
        Text(
            stringResource(R.string.auth_guest_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
