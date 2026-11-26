package com.studypilot.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.data.SessionStatus
import com.studypilot.app.data.StudySession
import com.studypilot.app.data.Subject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DayFormat = DateTimeFormatter.ofPattern("EEE d MMM")

fun formatMinutes(minutes: Int): String = when {
    minutes < 60 -> "$minutes min"
    minutes % 60 == 0 -> "${minutes / 60} h"
    else -> "${minutes / 60} h ${minutes % 60} min"
}

private fun dayTitle(epochDay: Long, today: Long): String {
    val label = LocalDate.ofEpochDay(epochDay).format(DayFormat)
    return when (epochDay - today) {
        0L -> "Today · $label"
        1L -> "Tomorrow · $label"
        else -> label
    }
}

@Composable
fun TimetableScreen(onBack: () -> Unit, vm: TimetableViewModel = viewModel()) {
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val topics by vm.topics.collectAsStateWithLifecycle()
    val draft by vm.draft.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var showGenerate by remember { mutableStateOf(false) }
    var showSessionDialog by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<StudySession?>(null) }
    val today = LocalDate.now().toEpochDay()
    val subjectById = subjects.associateBy { it.id }
    val topicNames = topics.associate { it.id to it.name }
    val draftList = draft
    val shown = draftList ?: sessions
    val errorText = error

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Column {
                    Text("Timetable", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Text("Your study sessions", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (errorText != null) {
                MessageCard(errorText, "Dismiss") { vm.clearError() }
                Spacer(Modifier.height(12.dp))
            }
            if (draftList != null) {
                DraftBanner(draftList, onAccept = { vm.acceptDraft() }, onDiscard = { vm.discardDraft() })
                Spacer(Modifier.height(12.dp))
            }
            if (draftList == null) { OutlinedButton(onClick = { editTarget = null; showSessionDialog = true }) { Text("+ Add session") }; Spacer(Modifier.height(8.dp)) }
            when {
                shown == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                shown.isEmpty() -> MessageCard(
                    if (subjects.isEmpty()) "Add subjects in the Planner first, then generate your timetable here." else "No sessions yet. Tap Generate plan to create a draft.",
                    null
                ) {}
                else -> {
                    val groups = shown.groupBy { it.dateEpochDay }.toSortedMap()
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        groups.forEach { (day, daySessions) ->
                            item { DayHeader(dayTitle(day, today), daySessions.sumOf { it.durationMinutes }) }
                            items(daySessions) { s ->
                                SessionCard(
                                    session = s,
                                    subject = subjectById[s.subjectId],
                                    topicName = s.topicId?.let { topicNames[it] },
                                    isDraft = draftList != null,
                                    isPast = s.dateEpochDay < today,
                                    onToggleDone = { vm.toggleDone(s) },
                                    onEdit = { editTarget = s; showSessionDialog = true },
                                    onDelete = { vm.delete(s) }
                                )
                            }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { if (subjects.isNotEmpty()) showGenerate = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Generate plan") }
        )
    }

    if (showSessionDialog && subjects.isNotEmpty()) SessionEditor(vm, subjects, editTarget) { showSessionDialog = false }
    if (showGenerate) {
        GenerateDialog(
            initialMinutes = vm.savedDailyMinutes,
            onDismiss = { showGenerate = false },
            onGenerate = { days, minutes ->
                vm.generate(days, minutes)
                showGenerate = false
            }
        )
    }
}

@Composable
private fun DraftBanner(draft: List<StudySession>, onAccept: () -> Unit, onDiscard: () -> Unit) {
    val total = draft.sumOf { it.durationMinutes }
    val dayCount = draft.map { it.dateEpochDay }.distinct().size
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Draft plan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text("${draft.size} sessions · ${formatMinutes(total)} over $dayCount days. Accepting replaces your upcoming planned sessions; completed sessions are kept.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAccept) { Text("Accept plan") }
                OutlinedButton(onClick = onDiscard) { Text("Discard") }
            }
        }
    }
}

@Composable
private fun DayHeader(title: String, minutes: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
        Text(formatMinutes(minutes), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SessionCard(
    session: StudySession,
    subject: Subject?,
    topicName: String?,
    isDraft: Boolean,
    isPast: Boolean,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val done = session.status == SessionStatus.DONE
    val detail = when {
        topicName != null && session.isRevision -> "$topicName · Revision"
        topicName != null -> topicName
        session.isRevision -> "General revision"
        else -> "General study"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.clickable { if (!isDraft) onEdit() }.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (isDraft) Spacer(Modifier.width(12.dp)) else Checkbox(checked = done, onCheckedChange = { onToggleDone() })
            Box(Modifier.size(12.dp).clip(CircleShape).background(subject?.let { Color(it.colorArgb) } ?: Color.Gray))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(subject?.name ?: "Unknown subject", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(detail, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!isDraft && isPast && !done) {
                    Text("Missed", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }
            }
            Text(formatMinutes(session.durationMinutes), fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
            if (!isDraft) {
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete session") }
            }
        }
    }
}

@Composable
private fun GenerateDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onGenerate: (Int, Int) -> Unit
) {
    var minutes by remember { mutableIntStateOf(initialMinutes) }
    var days by remember { mutableIntStateOf(7) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Generate plan") },
        text = {
            Column {
                Text("Daily study time", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (minutes > 30) minutes -= 30 }) { Icon(Icons.Filled.Remove, contentDescription = "Less time") }
                    Text(formatMinutes(minutes), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    IconButton(onClick = { if (minutes < 720) minutes += 30 }) { Icon(Icons.Filled.Add, contentDescription = "More time") }
                }
                Spacer(Modifier.height(8.dp))
                Text("Plan length", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 14).forEach { option ->
                        val selected = days == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { days = option }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$option days", fontSize = 14.sp, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("This only creates a draft. Nothing changes until you accept it.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = { onGenerate(days, minutes) }) { Text("Create draft") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
