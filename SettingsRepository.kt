package com.shubxfocus.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shubxfocus.app.ui.theme.AppThemeType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsStore by preferencesDataStore(name = "settings")

/** Stores user settings locally with Jetpack DataStore (real persistence). */
@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val themeKey = stringPreferencesKey("theme")
    private val guestKey = booleanPreferencesKey("guest_mode")
    private val designKey = stringPreferencesKey("timer_design")
    private val goalKey = intPreferencesKey("daily_goal_minutes")

    val theme: Flow<AppThemeType> =
        context.settingsStore.data.map { AppThemeType.fromKey(it[themeKey]) }

    /** True when the user chose "Continue as guest" (no account, local-only). */
    val guestMode: Flow<Boolean> =
        context.settingsStore.data.map { it[guestKey] ?: false }

    val timerDesign: Flow<TimerDesign> =
        context.settingsStore.data.map { TimerDesign.fromKey(it[designKey]) }

    /** Daily focus goal in minutes (default 120). Used for the focus score. */
    val dailyGoalMinutes: Flow<Int> =
        context.settingsStore.data.map { (it[goalKey] ?: DEFAULT_GOAL_MINUTES).coerceIn(MIN_GOAL, MAX_GOAL) }

    suspend fun setTimerDesign(design: TimerDesign) {
        context.settingsStore.edit { it[designKey] = design.key }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.settingsStore.edit { it[goalKey] = minutes.coerceIn(MIN_GOAL, MAX_GOAL) }
    }

    suspend fun setTheme(type: AppThemeType) {
        context.settingsStore.edit { it[themeKey] = type.key }
    }

    suspend fun setGuestMode(enabled: Boolean) {
        context.settingsStore.edit { it[guestKey] = enabled }
    }

    companion object {
        const val DEFAULT_GOAL_MINUTES = 120
        const val MIN_GOAL = 15
        const val MAX_GOAL = 600
    }
}
