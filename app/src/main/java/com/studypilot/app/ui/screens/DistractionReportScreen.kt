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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studypilot.app.domain.BlockEvent
import com.studypilot.app.domain.BlockLogic
import com.studypilot.app.domain.ReportRange
import com.studypilot.app.guard.BlockLog
import com.studypilot.app.guard.appLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@Composable
fun DistractionReportScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var events by remember { mutableStateOf<List<BlockEvent>?>(null) }
    var range by remember { mutableStateOf(ReportRange.WEEK) }
    var confirmClear by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        events = withContext(Dispatchers.IO) { BlockLog.readAll(context) }
    }
    val prefs = context.getSharedPreferences("studypilot_prefs", android.content.Context.MODE_PRIVATE)
    val emergencyCount = prefs.getInt("guard_emergency_count", 0)
    val emergencyLast = prefs.getLong("guard_emergency_last", 0L)
    val zone = ZoneId.systemDefault()
    val now = System.currentTimeMillis()
    val all = events

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Distraction report", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        Text(
            "Shows how often Focus Guard stopped an app during real focus sessions. Practice runs are not counted. It only counts while the accessibility service is on. Everything stays on your phone.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = range == ReportRange.TODAY, onClick = { range = ReportRange.TODAY }, label = { Text("Today") })
            FilterChip(selected = range == ReportRange.WEEK, onClick = { range = ReportRange.WEEK }, label = { Text("7 days") })
            FilterChip(selected = range == ReportRange.ALL, onClick = { range = ReportRange.ALL }, label = { Text("All time") })
        }
        Spacer(Modifier.height(10.dp))

        if (all == null) {
            Text("Loading...", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val summary = BlockLogic.summarize(all, BlockLogic.rangeStart(range, now, zone), now, zone)
            ReportCard {
                Text("${summary.total}", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    if (summary.total == 1) "time an app was stopped" else "times an app was stopped",
                    fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            ReportCard {
                Text("Most blocked apps", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                if (summary.perApp.isEmpty()) {
                    Text("Nothing blocked in this period.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val top = summary.perApp.take(8)
                    val max = top.first().count.toFloat()
                    top.forEach { item ->
                        BarRow(appLabel(context, item.packageName), item.count, item.count / max)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            ReportCard {
                Text("By day", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                if (summary.perDay.isEmpty()) {
                    Text("No days to show.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val days = summary.perDay.takeLast(14)
                    val max = days.maxOf { it.count }.toFloat()
                    val format = DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())
                    days.forEach { d ->
                        BarRow(LocalDate.ofEpochDay(d.epochDay).format(format), d.count, d.count / max)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            ReportCard {
                Text("Emergency unlocks", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text("Used so far: $emergencyCount", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (emergencyLast > 0L) {
                    val text = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(emergencyLast))
                    Text("Last used: $text", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { confirmClear = true }, enabled = all.isNotEmpty()) { Text("Clear report data") }
        }
        Spacer(Modifier.height(32.dp))
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear report data?") },
            text = { Text("This deletes the list of blocked apps on this phone. It cannot be undone. Your emergency unlock count stays.") },
            confirmButton = {
                TextButton(onClick = {
                    BlockLog.clear(context)
                    events = emptyList()
                    confirmClear = false
                }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ReportCard(content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun BarRow(label: String, count: Int, fraction: Float) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            Text("$count", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.height(3.dp))
        Box(
            Modifier.fillMaxWidth(fraction.coerceIn(0.03f, 1f)).height(8.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
        )
    }
}
