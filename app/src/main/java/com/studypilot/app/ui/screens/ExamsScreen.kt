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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.studypilot.app.data.Exam
import com.studypilot.app.data.Subject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val DateLabel = DateTimeFormatter.ofPattern("d MMM yyyy")

@Composable
fun ExamsScreen(onBack: () -> Unit, vm: ExamsViewModel = viewModel()) {
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val exams by vm.exams.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Exam?>(null) }
    var deleteTarget by remember { mutableStateOf<Exam?>(null) }
    val examList = exams
    val errorText = error
    val subjectById = subjects.associateBy { it.id }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Column {
                    Text("Exams", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Text("Countdown to your exams", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (errorText != null) {
                MessageCard(errorText, "Dismiss") { vm.clearError() }
                Spacer(Modifier.height(12.dp))
            }
            when {
                examList == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                examList.isEmpty() -> MessageCard(
                    if (subjects.isEmpty()) "Add a subject in the Planner first, then add its exams here." else "No exams yet. Tap Add exam.",
                    null
                ) {}
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(examList, key = { it.id }) { exam ->
                        ExamCard(
                            exam = exam,
                            subject = subjectById[exam.subjectId],
                            onEdit = { editTarget = exam; showDialog = true },
                            onDelete = { deleteTarget = exam }
                        )
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { if (subjects.isNotEmpty()) { editTarget = null; showDialog = true } },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Add exam") }
        )
    }

    if (showDialog && subjects.isNotEmpty()) {
        ExamDialog(
            initial = editTarget,
            subjects = subjects,
            onDismiss = { showDialog = false },
            onSave = { subjectId, name, day ->
                val target = editTarget
                if (target == null) vm.add(subjectId, name, day)
                else vm.update(target.copy(subjectId = subjectId, name = name, dateEpochDay = day))
                showDialog = false
            }
        )
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete ${target.name}?") },
            text = { Text("This exam will be removed.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(target); deleteTarget = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ExamCard(exam: Exam, subject: Subject?, onEdit: () -> Unit, onDelete: () -> Unit) {
    val date = LocalDate.ofEpochDay(exam.dateEpochDay)
    val days = ChronoUnit.DAYS.between(LocalDate.now(), date)
    val countdown = when {
        days > 1L -> "in $days days"
        days == 1L -> "tomorrow"
        days == 0L -> "today"
        days == -1L -> "yesterday"
        else -> "${-days} days ago"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(14.dp).clip(CircleShape).background(subject?.let { Color(it.colorArgb) } ?: Color.Gray))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(exam.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text("${subject?.name ?: "Unknown subject"} · ${date.format(DateLabel)}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(countdown, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit ${exam.name}") }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete ${exam.name}") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamDialog(
    initial: Exam?,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (Long, String, Long) -> Unit
) {
    var subjectId by remember { mutableLongStateOf(initial?.subjectId ?: subjects.first().id) }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var date by remember { mutableStateOf(initial?.let { LocalDate.ofEpochDay(it.dateEpochDay) } ?: LocalDate.now().plusDays(7)) }
    var showPicker by remember { mutableStateOf(false) }
    var triedSave by remember { mutableStateOf(false) }
    val trimmed = name.trim()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add exam" else "Edit exam") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Exam name (e.g. Midterm)") },
                    singleLine = true,
                    isError = triedSave && trimmed.isEmpty(),
                    supportingText = { if (triedSave && trimmed.isEmpty()) Text("Please enter a name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Subject", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState())) {
                    subjects.forEach { s ->
                        Row(
                            Modifier.fillMaxWidth().clickable { subjectId = s.id },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = subjectId == s.id, onClick = { subjectId = s.id })
                            Text(s.name, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Date: ${date.format(DateLabel)}")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                triedSave = true
                if (trimmed.isNotEmpty()) onSave(subjectId, trimmed, date.toEpochDay())
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
