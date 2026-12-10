package com.shubxfocus.app.ui.timer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shubxfocus.app.R
import com.shubxfocus.app.data.TimerDesign
import com.shubxfocus.app.timer.Phase
import com.shubxfocus.app.timer.SessionKind
import com.shubxfocus.app.timer.TimerState
import com.shubxfocus.app.ui.theme.GoldNeon
import com.shubxfocus.app.util.formatClock

fun SessionKind.labelRes(): Int = when (this) {
    SessionKind.FOCUS -> R.string.kind_focus
    SessionKind.SHORT_BREAK -> R.string.kind_short_break
    SessionKind.LONG_BREAK -> R.string.kind_long_break
}

@Composable
fun TimerPanel(
    state: TimerState,
    design: TimerDesign,
    immersiveOpen: Boolean,
    onImmersiveDismiss: () -> Unit,
    onOpenImmersive: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
    onEnd: () -> Unit,
) {
    val time = formatClock(state.remainingSeconds)
    val fractionLeft = if (state.plannedSeconds > 0) state.remainingSeconds / state.plannedSeconds.toFloat() else 0f
    val kindLabel = stringResource(state.kind.labelRes())

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(kindLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        if (state.pomodoro) {
            Text(stringResource(R.string.timer_blocks_done, state.blocksDone), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        when (design) {
            TimerDesign.CIRCULAR -> CircularTimer(fractionLeft, time)
            TimerDesign.MINIMAL, TimerDesign.IMMERSIVE -> MinimalTimer(time)
        }
        if (state.phase == Phase.PAUSED) {
            Text(stringResource(R.string.timer_paused), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TimerControls(state.phase, onPause, onResume, onReset, onEnd)
        if (design == TimerDesign.IMMERSIVE && !immersiveOpen) {
            OutlinedButton(onClick = onOpenImmersive, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.immersive_open))
            }
        }
    }

    if (design == TimerDesign.IMMERSIVE && immersiveOpen) {
        ImmersiveTimerDialog(kindLabel, time, fractionLeft, state.phase, onImmersiveDismiss, onPause, onResume, onReset, onEnd)
    }
}

@Composable
fun CircularTimer(fractionLeft: Float, time: String) {
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val arc = MaterialTheme.colorScheme.primary
    Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 14.dp.toPx()
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(arc, -90f, 360f * fractionLeft.coerceIn(0f, 1f), false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Text(time, fontSize = 48.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MinimalTimer(time: String) {
    Text(
        time,
        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 72.sp, fontFeatureSettings = "tnum"),
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
fun TimerControls(
    phase: Phase,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
    onEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (phase == Phase.PAUSED) {
            Button(onClick = onResume, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(stringResource(R.string.btn_resume)) }
        } else {
            Button(onClick = onPause, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(stringResource(R.string.btn_pause)) }
        }
        OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(stringResource(R.string.btn_reset)) }
        OutlinedButton(onClick = onEnd, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(stringResource(R.string.btn_end)) }
    }
}

/** Full-screen black view that keeps the screen on while it is open. */
@Composable
fun ImmersiveTimerDialog(
    kindLabel: String,
    time: String,
    fractionLeft: Float,
    phase: Phase,
    onDismiss: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
    onEnd: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        val view = LocalView.current
        DisposableEffect(view) {
            view.keepScreenOn = true
            onDispose { view.keepScreenOn = false }
        }
        Surface(Modifier.fillMaxSize(), color = Color.Black, contentColor = Color.White) {
            Column(
                Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(kindLabel, fontSize = 20.sp, color = GoldNeon)
                Spacer(Modifier.height(16.dp))
                Text(time, fontSize = 88.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(24.dp))
                LinearProgressIndicator(
                    progress = { fractionLeft.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(0.6f),
                    color = GoldNeon,
                    trackColor = Color.White.copy(alpha = 0.15f),
                )
                Spacer(Modifier.height(40.dp))
                TimerControls(phase, onPause, onResume, onReset, onEnd)
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.immersive_close), color = Color.White.copy(alpha = 0.7f)) }
            }
        }
    }
}
