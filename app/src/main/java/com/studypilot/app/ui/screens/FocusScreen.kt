package com.studypilot.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.domain.Phase
import com.studypilot.app.domain.PomodoroLogic
import com.studypilot.app.focus.FocusEngine

@Composable
fun FocusScreen(onBack: () -> Unit, onOpenHistory: () -> Unit, vm: FocusViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    var showSettings by remember { mutableStateOf(false) }
    val view = LocalView.current
    val starter = rememberFocusStarter()
    DisposableEffect(s.running) {
        view.keepScreenOn = s.running
        onDispose { view.keepScreenOn = false }
    }
    val started = s.running || s.remainingSeconds != s.totalSeconds
    val accent = if (s.phase == Phase.FOCUS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val filled = PomodoroLogic.dotsFilled(s.completedFocus, s.plan.sessionsBeforeLong, s.phase)

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Focus", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            IconButton(onClick = onOpenHistory) { Icon(Icons.Filled.History, contentDescription = "Focus history") }
        }
        Spacer(Modifier.height(8.dp))
        if (!starter.notificationsOn) { MessageCard("Notifications are off, so you will not be alerted when a session ends.", "Open settings") { starter.openSettings() }; Spacer(Modifier.height(8.dp)) }
        s.message?.let {
            MessageCard(it, "OK") { FocusEngine.dismissMessage() }
            Spacer(Modifier.height(8.dp))
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(selected = s.subjectId == null, onClick = { FocusEngine.setSubject(null) }, enabled = !s.running, label = { Text("No subject") })
            }
            items(subjects, key = { it.id }) { sub ->
                FilterChip(selected = s.subjectId == sub.id, onClick = { FocusEngine.setSubject(sub.id) }, enabled = !s.running, label = { Text(sub.name) })
            }
        }
        Spacer(Modifier.height(24.dp))
        Box(Modifier.align(Alignment.CenterHorizontally).size(260.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { PomodoroLogic.progress(s.remainingSeconds, s.totalSeconds) },
                modifier = Modifier.size(260.dp),
                strokeWidth = 14.dp,
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(PomodoroLogic.formatClock(s.remainingSeconds), fontSize = 56.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(PomodoroLogic.phaseLabel(s.phase), fontSize = 16.sp, color = accent)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(s.plan.sessionsBeforeLong) { i ->
                Box(
                    Modifier.size(12.dp).clip(CircleShape)
                        .background(if (i < filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "$filled of ${s.plan.sessionsBeforeLong} sessions before a long break",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { if (s.running) FocusEngine.pause() else starter.start() },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    when {
                        s.running -> "Pause"
                        started -> "Resume"
                        s.phase == Phase.FOCUS -> "Start"
                        else -> "Start break"
                    }
                )
            }
            OutlinedButton(
                onClick = { FocusEngine.reset() },
                enabled = started || s.completedFocus > 0 || s.phase != Phase.FOCUS,
                modifier = Modifier.weight(1f)
            ) { Text("Reset") }
        }
        if (s.phase != Phase.FOCUS) {
            TextButton(onClick = { FocusEngine.skipBreak() }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Skip break") }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { showSettings = !showSettings }) { Text(if (showSettings) "Hide timer settings" else "Timer settings") }
        if (showSettings) {
            if (started) {
                Text("Reset the timer to change these.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StepperRow("Focus", "${s.plan.focusMinutes} min", !started,
                { FocusEngine.updatePlan(s.plan.copy(focusMinutes = s.plan.focusMinutes - 5)) },
                { FocusEngine.updatePlan(s.plan.copy(focusMinutes = s.plan.focusMinutes + 5)) })
            StepperRow("Short break", "${s.plan.shortBreakMinutes} min", !started,
                { FocusEngine.updatePlan(s.plan.copy(shortBreakMinutes = s.plan.shortBreakMinutes - 1)) },
                { FocusEngine.updatePlan(s.plan.copy(shortBreakMinutes = s.plan.shortBreakMinutes + 1)) })
            StepperRow("Long break", "${s.plan.longBreakMinutes} min", !started,
                { FocusEngine.updatePlan(s.plan.copy(longBreakMinutes = s.plan.longBreakMinutes - 5)) },
                { FocusEngine.updatePlan(s.plan.copy(longBreakMinutes = s.plan.longBreakMinutes + 5)) })
            StepperRow("Sessions before long break", "${s.plan.sessionsBeforeLong}", !started,
                { FocusEngine.updatePlan(s.plan.copy(sessionsBeforeLong = s.plan.sessionsBeforeLong - 1)) },
                { FocusEngine.updatePlan(s.plan.copy(sessionsBeforeLong = s.plan.sessionsBeforeLong + 1)) })
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun StepperRow(label: String, value: String, enabled: Boolean, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
        IconButton(onClick = onMinus, enabled = enabled) { Icon(Icons.Filled.Remove, contentDescription = "Decrease $label") }
        Text(value, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(horizontal = 4.dp))
        IconButton(onClick = onPlus, enabled = enabled) { Icon(Icons.Filled.Add, contentDescription = "Increase $label") }
    }
}
