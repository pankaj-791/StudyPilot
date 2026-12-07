package com.studypilot.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.domain.AchievementState
import com.studypilot.app.ui.theme.Gold

@Composable
fun RewardsScreen(onBack: () -> Unit, vm: RewardsViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val s = state
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Rewards", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(8.dp))
        if (s == null) {
            Text("Loading...", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            RewardCard {
                Text("Level ${s.level.level}", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Gold)
                Text("${s.xp} XP in total", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { s.level.fraction }, modifier = Modifier.fillMaxWidth().height(8.dp))
                Spacer(Modifier.height(4.dp))
                Text(
                    "${s.level.xpIntoLevel} of ${s.level.xpForNext} XP to level ${s.level.level + 1}",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            RewardCard {
                Text("How XP works", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(
                    "1 XP for every focus minute. 10 XP for each finished focus session. 15 XP for each finished session where Focus Guard did not need to stop any app. 10 XP for each planned study session you finish. There are no penalties. Rewards are only for motivation and stay on this phone. Sessions from before the distraction report existed count as clean, because nothing was recorded for them.",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Achievements: ${s.unlockedCount} of ${s.achievements.size}",
                fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(6.dp))
            s.achievements.forEach { AchievementRow(it) }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun RewardCard(content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun AchievementRow(a: AchievementState) {
    Card(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(a.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Text(
                    if (a.unlocked) "Unlocked" else "${a.shownCurrent} / ${a.target}",
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    color = if (a.unlocked) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(a.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { a.fraction }, modifier = Modifier.fillMaxWidth().height(6.dp))
        }
    }
}
