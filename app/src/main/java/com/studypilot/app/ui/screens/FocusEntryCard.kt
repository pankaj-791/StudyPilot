package com.studypilot.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.studypilot.app.domain.PomodoroLogic
import com.studypilot.app.focus.FocusEngine

@Composable
fun FocusEntryCard(onOpenFocus: () -> Unit, todayMinutes: Int, totalMinutes: Int) {
    val s by FocusEngine.state.collectAsStateWithLifecycle()
    val started = s.running || s.remainingSeconds != s.totalSeconds
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenFocus),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Focus mode", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (started) "${PomodoroLogic.formatClock(s.remainingSeconds)} left" else "Start a Pomodoro session",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Focused today: ${formatMinutes(todayMinutes)}  |  Total: ${formatMinutes(totalMinutes)}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(onClick = onOpenFocus) { Text(if (started) "Open" else "Focus") }
        }
    }
}
