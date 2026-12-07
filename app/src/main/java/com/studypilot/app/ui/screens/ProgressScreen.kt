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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.ui.components.StudyPilotCard
import com.studypilot.app.ui.components.StudyPilotProgressBar
import com.studypilot.app.ui.components.StudyPilotSectionHeader
import com.studypilot.app.ui.components.StudyPilotTopBar
import com.studypilot.app.ui.theme.Dimens

@Composable
fun ProgressScreen(
    onOpenAchievements: () -> Unit,
    vm: HomeViewModel = viewModel(),
    rewardsVm: RewardsViewModel = viewModel()
) {
    val data by vm.dashboard.collectAsStateWithLifecycle()
    val rewards by rewardsVm.state.collectAsStateWithLifecycle()
    val d = data
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {
        StudyPilotTopBar(title = "Progress", subtitle = "Stay consistent!")
        if (d == null) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val totalSessions = d.doneCount + d.pendingCount + d.missedCount
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
                StatTile("Focused today", formatMinutes(d.focusTodayMinutes), Modifier.weight(1f))
                StatTile("Sessions done", "${d.doneCount} / $totalSessions", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
                StatTile("Day streak", "${d.streakDays}", Modifier.weight(1f))
                StatTile("Total focus", formatMinutes(d.focusTotalMinutes), Modifier.weight(1f))
            }
            val goal = if (d.todayPlannedMinutes == 0) 0f else (d.todayDoneMinutes.toFloat() / d.todayPlannedMinutes).coerceIn(0f, 1f)
            StudyPilotCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily study goal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Text("${(goal * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                StudyPilotProgressBar(goal)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (d.todayPlannedMinutes == 0) "Nothing planned today."
                    else "${formatMinutes(d.todayDoneMinutes)} of ${formatMinutes(d.todayPlannedMinutes)} planned study done",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StudyPilotSectionHeader("Subject progress")
            StudyPilotCard {
                if (!d.hasSubjects) {
                    Text("Add subjects in the Planner to track your progress.", color = MaterialTheme.colorScheme.onSurface)
                }
                d.subjectProgress.forEachIndexed { index, p ->
                    if (index > 0) Spacer(Modifier.height(14.dp))
                    val fraction = if (p.totalTopics == 0) 0f else p.completedTopics.toFloat() / p.totalTopics
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(p.subject.name, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Text(
                            if (p.totalTopics == 0) "No topics yet" else "${(fraction * 100).toInt()}%  (${p.completedTopics}/${p.totalTopics})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    StudyPilotProgressBar(fraction, color = Color(p.subject.colorArgb))
                }
            }
            StudyPilotSectionHeader("Achievements", actionLabel = "View all", onAction = onOpenAchievements)
            StudyPilotCard(onClick = onOpenAchievements) {
                val r = rewards
                if (r == null) {
                    Text("Loading...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(
                        "${r.unlockedCount} of ${r.achievements.size} unlocked",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Level ${r.level.level}  |  ${r.xp} XP  |  ${d.streakDays} day streak",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                "Small steps lead to big success.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StatTile(title: String, value: String, modifier: Modifier) {
    StudyPilotCard(modifier) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
