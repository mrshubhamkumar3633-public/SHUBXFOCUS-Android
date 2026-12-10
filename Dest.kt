package com.shubxfocus.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.shubxfocus.app.R

/**
 * Every screen in the app. [module] is the build module that implements it
 * (0 = already working). To add a screen: add an entry here, then a case in AppNavHost.
 */
enum class Dest(
    val route: String,
    @StringRes val title: Int,
    val icon: ImageVector,
    val module: Int,
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, 0),
    FOCUS("focus", R.string.nav_focus, Icons.Filled.PlayArrow, 0),
    TASKS("tasks", R.string.nav_tasks, Icons.Filled.CheckCircle, 4),
    PLANNER("planner", R.string.nav_planner, Icons.Filled.DateRange, 4),
    NOTES("notes", R.string.nav_notes, Icons.Filled.Edit, 4),
    AI("ai", R.string.nav_ai, Icons.Filled.Face, 8),
    REPORTS("reports", R.string.nav_reports, Icons.Filled.List, 9),
    SOUNDS("sounds", R.string.nav_sounds, Icons.Filled.Favorite, 5),
    BLOCKING("blocking", R.string.nav_blocking, Icons.Filled.Lock, 6),
    PROFILE("profile", R.string.nav_profile, Icons.Filled.Person, 0),
    SETTINGS("settings", R.string.nav_settings, Icons.Filled.Settings, 0),
    PREMIUM("premium", R.string.nav_premium, Icons.Filled.Star, 8),
    HELP("help", R.string.nav_help, Icons.Filled.Info, 9),
    FEEDBACK("feedback", R.string.nav_feedback, Icons.Filled.Email, 9),
    BACKUP("backup", R.string.nav_backup, Icons.Filled.Refresh, 7);

    companion object {
        val bottomBar = listOf(HOME, FOCUS, TASKS, PLANNER)
        val drawer = entries.filter { it !in bottomBar }
    }
}
