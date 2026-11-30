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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.data.QuizQuestion
import com.studypilot.app.domain.QuizScoring
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val AttemptFormat = DateTimeFormatter.ofPattern("d MMM, h:mm a")

@Composable
fun QuizDetailScreen(onBack: () -> Unit, onStart: (Long) -> Unit, vm: QuizDetailViewModel = viewModel()) {
    val quiz by vm.quiz.collectAsStateWithLifecycle()
    val questions by vm.questions.collectAsStateWithLifecycle()
    val attempts by vm.attempts.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<QuizQuestion?>(null) }
    var toDelete by remember { mutableStateOf<QuizQuestion?>(null) }
    val q = quiz
    val errorText = error

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text(q?.title ?: "Quiz", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (q == null) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)) {
                    if (errorText != null) {
                        item { MessageCard(errorText, "Dismiss") { vm.clearError() } }
                    }
                    item {
                        Button(onClick = { onStart(q.id) }, enabled = questions.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                            Text(if (questions.isEmpty()) "Add a question to start" else "Start quiz (${questions.size} questions)")
                        }
                    }
                    if (attempts.isNotEmpty()) {
                        item { Text("History", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground) }
                        items(attempts.take(5), key = { "a" + it.id }) { a ->
                            Text(
                                "${Instant.ofEpochMilli(a.takenAt).atZone(ZoneId.systemDefault()).format(AttemptFormat)}  -  ${a.score}/${a.total} (${QuizScoring.percent(a.score, a.total)}%)",
                                fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item { Text("Questions (${questions.size})", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground) }
                    if (questions.isEmpty()) {
                        item { MessageCard("No questions yet. Tap Add question.", null) {} }
                    }
                    items(questions, key = { "q" + it.id }) { question ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { editing = question },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(question.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("Answer: ${question.optionList()[question.correctIndex]}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { toDelete = question }) { Icon(Icons.Filled.Delete, contentDescription = "Delete question") }
                            }
                        }
                    }
                }
            }
        }
        if (q != null) {
            ExtendedFloatingActionButton(
                onClick = { creating = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add question") }
            )
        }
    }

    if (creating || editing != null) {
        QuestionDialog(
            existing = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { text, options, correct, explanation ->
                vm.saveQuestion(editing, text, options, correct, explanation)
                creating = false
                editing = null
            }
        )
    }
    toDelete?.let { question ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete this question?") },
            text = { Text("This cannot be undone.") },
            confirmButton = { TextButton(onClick = { vm.deleteQuestion(question); toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun QuestionDialog(existing: QuizQuestion?, onDismiss: () -> Unit, onSave: (String, List<String>, Int, String) -> Unit) {
    var text by remember { mutableStateOf(existing?.text ?: "") }
    val options = remember { mutableStateListOf(existing?.optionA ?: "", existing?.optionB ?: "", existing?.optionC ?: "", existing?.optionD ?: "") }
    var correct by remember { mutableStateOf(existing?.correctIndex ?: 0) }
    var explanation by remember { mutableStateOf(existing?.explanation ?: "") }
    val valid = text.isNotBlank() && QuizScoring.isValid(options.toList(), correct)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New question" else "Edit question") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = text, onValueChange = { if (it.length <= 400) text = it }, label = { Text("Question") }, maxLines = 5, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Text("Fill all 4 options (all different). Tap the circle next to the correct one.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                options.forEachIndexed { i, value ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = correct == i, onClick = { correct = i })
                        OutlinedTextField(
                            value = value,
                            onValueChange = { if (it.length <= 200) options[i] = it },
                            label = { Text("Option ${'A' + i}") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = explanation, onValueChange = { if (it.length <= 500) explanation = it }, label = { Text("Explanation (optional)") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(enabled = valid, onClick = { onSave(text, options.toList(), correct, explanation) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
