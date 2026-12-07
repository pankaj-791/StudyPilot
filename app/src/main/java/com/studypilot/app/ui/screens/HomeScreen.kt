package com.studypilot.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.domain.DashboardData
import com.studypilot.app.domain.PomodoroLogic
import com.studypilot.app.focus.FocusEngine
import com.studypilot.app.guard.GuardSettings
import com.studypilot.app.guard.StrictMode
import com.studypilot.app.ui.components.StudyPilotButton
import com.studypilot.app.ui.components.StudyPilotCard
import com.studypilot.app.ui.components.StudyPilotCircularProgress
import com.studypilot.app.ui.components.StudyPilotProgressBar
import com.studypilot.app.ui.components.StudyPilotSegmented
import com.studypilot.app.ui.theme.Dimens
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(
    userName: String,
    onOpenTimetable: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenGuard: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenSettings: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val data by vm.dashboard.collectAsStateWithLifecycle()
    val d = data
    val today = LocalDate.now().toEpochDay()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Hello,", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(userName, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                Text("Let's make today productive!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        FocusModeCard(onOpenFocus)
        if (d == null) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            TodayCard(d, onOpenTimetable)
            GuardEntryCard(onOpenGuard)
            RewardsEntryCard(onOpenRewards)
            NextSessionCard(d, today, onOpenTimetable)
            ExamCard(d, today)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun FocusModeCard(onOpenFocus: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { FocusEngine.attach(context) }
    StrictMode.init(context)
    val s by FocusEngine.state.collectAsStateWithLifecycle()
    val starter = rememberFocusStarter()
    var strictOn by remember { mutableStateOf(StrictMode.isOn(context)) }
    val locked = StrictMode.isLocked()
    val accent = if (s.phase.name == "FOCUS") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
    StudyPilotCard {
        Row(Modifier.fillMaxWidth().clickable(onClick = onOpenFocus), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Focus Mode", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open focus screen", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(12.dp))
        StudyPilotSegmented(
            options = listOf("Normal", "Strict mode"),
            selectedIndex = if (strictOn) 1 else 0,
            onSelect = { index ->
                if (!locked) {
                    strictOn = index == 1
                    StrictMode.setOn(context, strictOn)
                    if (strictOn) GuardSettings.saveBlockDuringFocus(context, true)
                }
            }
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (locked) "Strict Mode is locked while a guarded session runs."
            else if (strictOn) "Strict: Pause and Reset lock during a guarded focus session. Needs Focus Guard set up."
            else "Normal: you can pause or reset any time.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            StudyPilotCircularProgress(
                fraction = PomodoroLogic.progress(s.remainingSeconds, s.totalSeconds),
                diameter = 220.dp,
                strokeWidth = 12.dp,
                color = accent
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(PomodoroLogic.formatClock(s.remainingSeconds), fontSize = 44.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(PomodoroLogic.phaseLabel(s.phase), style = MaterialTheme.typography.bodyMedium, color = accent)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StudyPilotButton(
                text = if (s.running) "Pause" else "Start",
                onClick = { if (s.running) FocusEngine.pause() else starter.start() },
                modifier = Modifier.weight(1f),
                icon = if (s.running) Icons.Filled.Pause else Icons.Filled.PlayArrow
            )
            StudyPilotButton(
                text = "Reset",
                onClick = { FocusEngine.reset() },
                modifier = Modifier.weight(1f),
                secondary = true,
                icon = Icons.Filled.Refresh
            )
        }
        s.message?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun TodayCard(d: DashboardData, onOpenTimetable: () -> Unit) {
    val fraction = if (d.todayPlannedMinutes == 0) 0f else (d.todayDoneMinutes.toFloat() / d.todayPlannedMinutes).coerceIn(0f, 1f)
    StudyPilotCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Your progress today", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("${formatMinutes(d.focusTodayMinutes)} focused", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(10.dp))
        StudyPilotProgressBar(fraction)
        Spacer(Modifier.height(6.dp))
        if (d.todayPlannedMinutes == 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Nothing planned today.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                TextButton(onClick = onOpenTimetable) { Text("Plan your day") }
            }
        } else {
            Text(
                "${formatMinutes(d.todayDoneMinutes)} of ${formatMinutes(d.todayPlannedMinutes)} planned study done",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NextSessionCard(d: DashboardData, today: Long, onOpenTimetable: () -> Unit) {
    val next = d.nextSession
    StudyPilotCard {
        Text("Next session", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (next == null) {
            Text("No upcoming sessions.", color = MaterialTheme.colorScheme.onSurface)
            TextButton(onClick = onOpenTimetable) { Text("Open timetable") }
        } else {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(d.nextSessionSubject?.let { Color(it.colorArgb) } ?: Color.Gray))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(d.nextSessionSubject?.name ?: "Unknown subject", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(d.nextSessionTopic ?: if (next.isRevision) "General revision" else "General study", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(dayTitle(next.dateEpochDay, today), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
                Text(formatMinutes(next.durationMinutes), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            }
            if (d.pendingCount > 0 || d.missedCount > 0) {
                Spacer(Modifier.height(8.dp))
                Row {
                    Text("Pending: ${d.pendingCount}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    if (d.missedCount > 0) Text("Missed: ${d.missedCount}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ExamCard(d: DashboardData, today: Long) {
    val exam = d.nextExam
    StudyPilotCard {
        Text("Upcoming exam", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (exam == null) {
            Text("No upcoming exams. Add one in Planner > Exams.", color = MaterialTheme.colorScheme.onSurface)
        } else {
            val days = ChronoUnit.DAYS.between(LocalDate.ofEpochDay(today), LocalDate.ofEpochDay(exam.dateEpochDay))
            Spacer(Modifier.height(4.dp))
            Text(exam.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(d.nextExamSubject?.name ?: "Unknown subject", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(if (days == 0L) "Today" else if (days == 1L) "Tomorrow" else "In $days days", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
