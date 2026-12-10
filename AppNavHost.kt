package com.shubxfocus.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.shubxfocus.app.ui.screens.FocusScreen
import com.shubxfocus.app.ui.screens.HomeScreen
import com.shubxfocus.app.ui.screens.PlaceholderScreen
import com.shubxfocus.app.ui.screens.ProfileScreen
import com.shubxfocus.app.ui.screens.SettingsScreen
import com.shubxfocus.app.ui.theme.AppThemeType

@Composable
fun AppNavHost(
    navController: NavHostController,
    selectedTheme: AppThemeType,
    onThemeSelected: (AppThemeType) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(navController, startDestination = Dest.HOME.route, modifier = modifier) {
        Dest.entries.forEach { dest ->
            composable(dest.route) {
                when (dest) {
                    Dest.HOME -> HomeScreen(onStartFocus = {
                        navController.navigate(Dest.FOCUS.route) { launchSingleTop = true }
                    })
                    Dest.FOCUS -> FocusScreen()
                    Dest.PROFILE -> ProfileScreen()
                    Dest.SETTINGS -> SettingsScreen(selectedTheme, onThemeSelected)
                    else -> PlaceholderScreen(dest)
                }
            }
        }
    }
}
