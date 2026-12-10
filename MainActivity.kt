package com.shubxfocus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shubxfocus.app.data.AuthState
import com.shubxfocus.app.ui.auth.AuthScreen
import com.shubxfocus.app.ui.main.MainScaffold
import com.shubxfocus.app.ui.main.MainViewModel
import com.shubxfocus.app.ui.theme.ShubXFocusTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { vm.auth.value is AuthState.Loading }
        enableEdgeToEdge()
        setContent {
            val theme = vm.theme.collectAsStateWithLifecycle().value
            val auth = vm.auth.collectAsStateWithLifecycle().value
            ShubXFocusTheme(themeType = theme) {
                when (auth) {
                    AuthState.Loading ->
                        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
                    AuthState.SignedOut -> AuthScreen()
                    else -> MainScaffold(selectedTheme = theme, onThemeSelected = vm::setTheme)
                }
            }
        }
    }
}
