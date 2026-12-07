package com.studypilot.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.domain.DashboardData
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(userName: String, onOpenTimetable: () -> Unit, onOpenFocus: () -> Unit, onOpenGuard: () -> Unit, onOpenRewards: () -> Unit, onOpenSettings: () -> Unit, vm: HomeViewModel = viewModel()) {
    val data by vm.dashboard.collectAsStateWithLifecycle()
    val d = data
    val today = LocalDate.now().toEpochDay()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { IconButton(onClick = onOpenSettings) { Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant) } }
        Text("Hello, $userName!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        if (d == null) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Text(if (d.streakDays > 0) "${d.streakDays}-day streak. Keep it going!" else "Let's get studying today.", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            GoalCard(d, onOpenTimetable)
            FocusEntryCard(onOpenFocus, d.focusTodayMinutes, d.focusTotalMinutes)
        Spacer(Modifier.height(12.dp))
        GuardEntryCard(onOpenGuard)
        Spacer(Modifier.height(12.dp))
        RewardsEntryCard(onOpenRewards)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Study time", formatMinutes(d.totalDoneMinutes), Modifier.weight(1f))
                StatCard("Sessions done", "${d.doneCount}", Modifier.weight(1f))
                StatCard("Day streak", "${d.streakDays}", Modifier.weight(1f))
            }
            PendingCard(d)
            NextSessionCard(d, today, onOpenTimetable)
            ExamCard(d, today)
            SubjectProgressCard(d)
        }
    }
}

@Composable
private fun DashCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun GoalCard(d: DashboardData, onOpenTimetable: () -> Unit) {
    val fraction = if (d.todayPlannedMinutes == 0) 0f else (d.todayDoneMinutes.toFloat() / d.todayPlannedMinutes).coerceIn(0f, 1f)
    DashCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Today's goal", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (d.todayPlannedMinutes == 0) {
                    Text("Nothing planned", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    TextButton(onClick = onOpenTimetable) { Text("Plan your day") }
                } else {
                    Text(formatMinutes(d.todayPlannedMinutes), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("${formatMinutes(d.todayDoneMinutes)} done", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.size(72.dp),
                    strokeWidth = 8.dp,
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text("${(fraction * 100).toInt()}%", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
            Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PendingCard(d: DashboardData) {
    DashCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Pending sessions: ${d.pendingCount}", color = MaterialTheme.colorScheme.onSurface)
            if (d.missedCount > 0) {
                Text("Missed: ${d.missedCount}", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun NextSessionCard(d: DashboardData, today: Long, onOpenTimetable: () -> Unit) {
    val next = d.nextSession
    DashCard {
        Text("Next session", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (next == null) {
            Text("No upcoming sessions.", color = MaterialTheme.colorScheme.onSurface)
            TextButton(onClick = onOpenTimetable) { Text("Open timetable") }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(d.nextSessionSubject?.let { Color(it.colorArgb) } ?: Color.Gray))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(d.nextSessionSubject?.name ?: "Unknown subject", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Text(d.nextSessionTopic ?: if (next.isRevision) "General revision" else "General study", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(dayTitle(next.dateEpochDay, today), fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                }
                Text(formatMinutes(next.durationMinutes), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun ExamCard(d: DashboardData, today: Long) {
    val exam = d.nextExam
    DashCard {
        Text("Upcoming exam", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (exam == null) {
            Text("No upcoming exams. Add one in Planner > Exams.", color = MaterialTheme.colorScheme.onSurface)
        } else {
            val days = ChronoUnit.DAYS.between(LocalDate.ofEpochDay(today), LocalDate.ofEpochDay(exam.dateEpochDay))
            Text(exam.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(d.nextExamSubject?.name ?: "Unknown subject", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(if (days == 0L) "Today" else if (days == 1L) "Tomorrow" else "In $days days", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun SubjectProgressCard(d: DashboardData) {
    DashCard {
        Text("Subject progress", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!d.hasSubjects) {
            Text("Add subjects in the Planner to track your progress.", color = MaterialTheme.colorScheme.onSurface)
        }
        d.subjectProgress.forEach { p ->
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(p.subject.name, color = MaterialTheme.colorScheme.onSurface)
                Text(if (p.totalTopics == 0) "No topics yet" else "${p.completedTopics}/${p.totalTopics} topics", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { if (p.totalTopics == 0) 0f else p.completedTopics.toFloat() / p.totalTopics },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = Color(p.subject.colorArgb),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
