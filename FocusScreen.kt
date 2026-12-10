package com.shubxfocus.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shubxfocus.app.R
import com.shubxfocus.app.data.TimerDesign
import com.shubxfocus.app.data.db.FocusSessionEntity
import com.shubxfocus.app.timer.FocusConfigUi
import com.shubxfocus.app.timer.Phase
import com.shubxfocus.app.timer.SessionKind
import com.shubxfocus.app.ui.components.GlassCard
import com.shubxfocus.app.ui.timer.TimerPanel
import com.shubxfocus.app.ui.timer.labelRes
import com.shubxfocus.app.util.formatDurationShort
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun FocusScreen(vm: FocusViewModel = hiltViewModel()) {
    val timer by vm.timer.collectAsStateWithLifecycle()
    val cfg by vm.config.collectAsStateWithLifecycle()
    val design by vm.design.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var immersiveOpen by rememberSaveable { mutableStateOf(true) }
    var toDelete by remember { mutableStateOf<String?>(null) }

    // Notification permission is asked only now (when a timer starts). The timer works without it.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.start() }
    fun onStart() {
        immersiveOpen = true
        val needsPermission = Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) else vm.start()
    }

    val active = timer.phase == Phase.RUNNING || timer.phase == Phase.PAUSED

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            if (active) {
                TimerPanel(
                    state = timer, design = design, immersiveOpen = immersiveOpen,
                    onImmersiveDismiss = { immersiveOpen = false }, onOpenImmersive = { immersiveOpen = true },
                    onPause = vm::pause, onResume = vm::resume, onReset = vm::reset, onEnd = vm::end,
                )
            } else {
                ConfigCard(
                    cfg = cfg, design = design, goal = stats.goalMinutes,
                    onEdit = vm::edit, onDesign = vm::setDesign, onGoal = vm::setGoal,
                    onStart = ::onStart,
                )
            }
        }
        item {
            Text(stringResource(R.string.focus_recent), style = MaterialTheme.typography.titleMedium)
        }
        if (sessions.isEmpty()) {
            item {
                Text(stringResource(R.string.focus_no_sessions), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(sessions.take(30), key = { it.id }) { s ->
                SessionRow(s, onDelete = { toDelete = s.id })
            }
        }
    }

    if (timer.phase == Phase.FINISHED) {
        val summary = timer.summary
        AlertDialog(
            onDismissRequest = vm::dismissSummary,
            confirmButton = { TextButton(onClick = vm::dismissSummary) { Text(stringResource(R.string.btn_ok)) } },
            title = { Text(stringResource(R.string.summary_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (summary == null || summary.focusedSeconds == 0) {
                        Text(stringResource(R.string.summary_none))
                    } else {
                        Text(stringResource(R.string.summary_focused, formatDurationShort(summary.focusedSeconds)))
                        Text(stringResource(R.string.summary_blocks, summary.focusBlocks))
                    }
                    if (summary?.endedEarly == true) Text(stringResource(R.string.summary_early))
                    Text(stringResource(R.string.summary_today, formatDurationShort(stats.todaySeconds), stats.goalMinutes))
                    Text(stringResource(R.string.summary_score, stats.score))
                    Text(stringResource(R.string.summary_streak, stats.streak))
                    if (summary?.saveFailed == true) {
                        Text(stringResource(R.string.summary_save_failed), color = MaterialTheme.colorScheme.error)
                    }
                }
            },
        )
    }

    toDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_body)) },
            confirmButton = {
                TextButton(onClick = { vm.deleteSession(id); toDelete = null }) { Text(stringResource(R.string.btn_delete)) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.btn_cancel)) } },
        )
    }
}

@Composable
private fun ConfigCard(
    cfg: FocusConfigUi,
    design: TimerDesign,
    goal: Int,
    onEdit: (( FocusConfigUi) -> FocusConfigUi) -> Unit,
    onDesign: (TimerDesign) -> Unit,
    onGoal: (Int) -> Unit,
    onStart: () -> Unit,
) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ChipRow {
                listOf(25, 45, 60).forEach { m ->
                    FilterChip(
                        selected = cfg.preset == m, onClick = { onEdit { it.copy(preset = m) } },
                        label = { Text(stringResource(R.string.focus_minutes_label, m)) },
                    )
                }
                FilterChip(
                    selected = cfg.preset == 0, onClick = { onEdit { it.copy(preset = 0) } },
                    label = { Text(stringResource(R.string.focus_preset_custom)) },
                )
            }
            if (cfg.preset == 0) {
                OutlinedTextField(
                    value = cfg.customText,
                    onValueChange = { v -> onEdit { it.copy(customText = v.filter(Char::isDigit).take(3)) } },
                    label = { Text(stringResource(R.string.focus_custom_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.focus_pomodoro), Modifier.weight(1f))
                Switch(checked = cfg.pomodoro, onCheckedChange = { v -> onEdit { it.copy(pomodoro = v) } })
            }
            if (cfg.pomodoro) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cfg.shortBreakText,
                        onValueChange = { v -> onEdit { it.copy(shortBreakText = v.filter(Char::isDigit).take(2)) } },
                        label = { Text(stringResource(R.string.focus_short_break)) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = cfg.longBreakText,
                        onValueChange = { v -> onEdit { it.copy(longBreakText = v.filter(Char::isDigit).take(3)) } },
                        label = { Text(stringResource(R.string.focus_long_break)) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            ChipRow {
                FilterChip(selected = cfg.profile == "study", onClick = { onEdit { it.copy(profile = "study") } }, label = { Text(stringResource(R.string.profile_study)) })
                FilterChip(selected = cfg.profile == "work", onClick = { onEdit { it.copy(profile = "work") } }, label = { Text(stringResource(R.string.profile_work)) })
            }
            OutlinedTextField(
                value = cfg.label,
                onValueChange = { v -> onEdit { it.copy(label = v.take(120)) } },
                label = { Text(stringResource(R.string.focus_label_hint)) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )

            Text(stringResource(R.string.focus_design), style = MaterialTheme.typography.titleMedium)
            ChipRow {
                FilterChip(selected = design == TimerDesign.CIRCULAR, onClick = { onDesign(TimerDesign.CIRCULAR) }, label = { Text(stringResource(R.string.design_circular)) })
                FilterChip(selected = design == TimerDesign.MINIMAL, onClick = { onDesign(TimerDesign.MINIMAL) }, label = { Text(stringResource(R.string.design_minimal)) })
                FilterChip(selected = design == TimerDesign.IMMERSIVE, onClick = { onDesign(TimerDesign.IMMERSIVE) }, label = { Text(stringResource(R.string.design_immersive)) })
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.focus_goal), Modifier.weight(1f))
                TextButton(onClick = { onGoal(goal - 15) }) { Text("−") }
                Text("$goal", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { onGoal(goal + 15) }) { Text("+") }
            }

            Button(
                onClick = onStart, enabled = cfg.toConfig() != null,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) { Text(stringResource(R.string.focus_start)) }
            Text(
                stringResource(R.string.focus_notif_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChipRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

private val dateFormat: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)

@Composable
private fun SessionRow(s: FocusSessionEntity, onDelete: () -> Unit) {
    val kind = SessionKind.entries.firstOrNull { it.key == s.kind } ?: SessionKind.FOCUS
    val whenText = dateFormat.format(Instant.ofEpochMilli(s.startedAt).atZone(ZoneId.systemDefault()))
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(kind.labelRes()) + " · " + formatDurationShort(s.focusedSeconds),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(whenText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    stringResource(if (s.completed) R.string.session_completed else R.string.session_ended_early) +
                        (s.label?.let { " · $it" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.btn_delete))
            }
        }
    }
}
