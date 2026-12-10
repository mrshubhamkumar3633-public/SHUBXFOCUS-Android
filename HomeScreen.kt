package com.shubxfocus.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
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
import com.shubxfocus.app.data.StatsCalculator
import com.shubxfocus.app.ui.components.GlassCard
import com.shubxfocus.app.util.formatDurationShort

/** Dashboard. All numbers come from the sessions saved on this device. */
@Composable
fun HomeScreen(onStartFocus: () -> Unit, vm: HomeViewModel = hiltViewModel()) {
    val stats by vm.stats.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        GlassCard(Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.home_score_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.home_score_value, stats.score), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { stats.score / 100f }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.home_score_goal, formatDurationShort(stats.todaySeconds), stats.goalMinutes),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                stringResource(R.string.home_score_formula),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        GlassCard(Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.home_streak_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.home_streak_value, stats.streak), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.home_streak_best, stats.bestStreak), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.home_streak_rule, StatsCalculator.STREAK_MIN_SECONDS / 60),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Button(onClick = onStartFocus, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.home_start))
        }
    }
}
