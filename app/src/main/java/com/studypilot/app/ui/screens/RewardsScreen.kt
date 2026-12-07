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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.domain.AchievementState
import com.studypilot.app.ui.components.StudyPilotCard
import com.studypilot.app.ui.components.StudyPilotCircularProgress
import com.studypilot.app.ui.components.StudyPilotProgressBar
import com.studypilot.app.ui.components.StudyPilotSectionHeader
import com.studypilot.app.ui.components.StudyPilotTopBar
import com.studypilot.app.ui.theme.Dimens
import com.studypilot.app.ui.theme.studyColors

@Composable
fun RewardsScreen(onBack: () -> Unit, vm: RewardsViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val s = state
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {
        StudyPilotTopBar(
            title = "Achievements",
            onBack = onBack,
            action = { Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaterialTheme.studyColors.gold) }
        )
        if (s == null) {
            Text("Loading...", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val percent = if (s.achievements.isEmpty()) 0f else s.unlockedCount.toFloat() / s.achievements.size
            StudyPilotCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Total achievements", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${s.achievements.size}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Completed", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${s.unlockedCount}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    StudyPilotCircularProgress(fraction = percent, diameter = 64.dp, strokeWidth = 6.dp) {
                        Text("${(percent * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            StudyPilotCard {
                Text("Level ${s.level.level}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.studyColors.gold)
                Text("${s.xp} XP in total", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                StudyPilotProgressBar(s.level.fraction, color = MaterialTheme.studyColors.gold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${s.level.xpIntoLevel} of ${s.level.xpForNext} XP to level ${s.level.level + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StudyPilotCard {
                Text("How XP works", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(
                    "1 XP for every focus minute. 10 XP for each finished focus session. 15 XP for each finished session where Focus Guard did not need to stop any app. 10 XP for each planned study session you finish. There are no penalties. Rewards are only for motivation and stay on this phone. Sessions from before the distraction report existed count as clean, because nothing was recorded for them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StudyPilotSectionHeader("All achievements")
            s.achievements.forEach { AchievementCard(it) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun achievementIcon(id: String): ImageVector = when (id) {
    "first_focus" -> Icons.Filled.Flag
    "sessions_10" -> Icons.Filled.Bolt
    "sessions_50" -> Icons.Filled.Repeat
    "hours_10" -> Icons.Filled.Timer
    "hours_50" -> Icons.Filled.Schedule
    "streak_3", "streak_7", "streak_30" -> Icons.Filled.LocalFireDepartment
    "clean_1", "clean_10" -> Icons.Filled.Shield
    "guard_rails" -> Icons.Filled.Lock
    else -> Icons.Filled.Star
}

@Composable
private fun AchievementCard(a: AchievementState) {
    val gold = MaterialTheme.studyColors.gold
    StudyPilotCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    achievementIcon(a.id),
                    contentDescription = null,
                    tint = if (a.unlocked) gold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(a.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(a.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!a.unlocked) {
                    Spacer(Modifier.height(6.dp))
                    StudyPilotProgressBar(a.fraction)
                    Spacer(Modifier.height(2.dp))
                    Text("${a.shownCurrent} / ${a.target}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(8.dp))
            if (a.unlocked) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Unlocked", tint = MaterialTheme.studyColors.success)
            } else {
                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
