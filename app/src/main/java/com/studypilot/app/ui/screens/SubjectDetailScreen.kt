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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.data.Chapter
import com.studypilot.app.data.Topic

private sealed interface DialogState {
    data object AddChapter : DialogState
    data class EditChapter(val chapter: Chapter) : DialogState
    data class AddTopic(val chapter: Chapter) : DialogState
    data class EditTopic(val topic: Topic) : DialogState
}

private sealed interface DeleteTarget {
    data class OfChapter(val chapter: Chapter) : DeleteTarget
    data class OfTopic(val topic: Topic) : DeleteTarget
}

@Composable
fun SubjectDetailScreen(onBack: () -> Unit, vm: SubjectDetailViewModel = viewModel()) {
    val subject by vm.subject.collectAsStateWithLifecycle()
    val chapters by vm.chapters.collectAsStateWithLifecycle()
    val topics by vm.topics.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<DialogState?>(null) }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }
    val chapterList = chapters
    val errorText = error

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Column {
                    Text(subject?.name ?: "", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    if (chapterList != null) {
                        Text("${chapterList.count { it.isCompleted }}/${chapterList.size} chapters · ${topics.count { it.isCompleted }}/${topics.size} topics done", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (errorText != null) {
                MessageCard(errorText, "Dismiss") { vm.clearError() }
                Spacer(Modifier.height(12.dp))
            }
            when {
                chapterList == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                chapterList.isEmpty() -> MessageCard("No chapters yet. Tap Add chapter to start.", null) {}
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(chapterList, key = { it.id }) { chapter ->
                        ChapterCard(
                            chapter = chapter,
                            topics = topics.filter { it.chapterId == chapter.id },
                            onChapterChange = { vm.updateChapter(it) },
                            onEditChapter = { dialog = DialogState.EditChapter(chapter) },
                            onDeleteChapter = { deleteTarget = DeleteTarget.OfChapter(chapter) },
                            onAddTopic = { dialog = DialogState.AddTopic(chapter) },
                            onTopicChange = { vm.updateTopic(it) },
                            onEditTopic = { dialog = DialogState.EditTopic(it) },
                            onDeleteTopic = { deleteTarget = DeleteTarget.OfTopic(it) }
                        )
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { dialog = DialogState.AddChapter },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Add chapter") }
        )
    }

    when (val d = dialog) {
        null -> Unit
        is DialogState.AddChapter -> NameDialog(
            title = "Add chapter",
            label = "Chapter name",
            initial = "",
            existing = chapterList.orEmpty().map { it.name },
            onDismiss = { dialog = null },
            onSave = { vm.addChapter(it); dialog = null }
        )
        is DialogState.EditChapter -> NameDialog(
            title = "Edit chapter",
            label = "Chapter name",
            initial = d.chapter.name,
            existing = chapterList.orEmpty().filter { it.id != d.chapter.id }.map { it.name },
            onDismiss = { dialog = null },
            onSave = { vm.updateChapter(d.chapter.copy(name = it)); dialog = null }
        )
        is DialogState.AddTopic -> NameDialog(
            title = "Add topic",
            label = "Topic name",
            initial = "",
            existing = topics.filter { it.chapterId == d.chapter.id }.map { it.name },
            onDismiss = { dialog = null },
            onSave = { vm.addTopic(d.chapter.id, it); dialog = null }
        )
        is DialogState.EditTopic -> NameDialog(
            title = "Edit topic",
            label = "Topic name",
            initial = d.topic.name,
            existing = topics.filter { it.chapterId == d.topic.chapterId && it.id != d.topic.id }.map { it.name },
            onDismiss = { dialog = null },
            onSave = { vm.updateTopic(d.topic.copy(name = it)); dialog = null }
        )
    }

    deleteTarget?.let { target ->
        val message = when (target) {
            is DeleteTarget.OfChapter -> "Delete chapter \"${target.chapter.name}\" and all its topics?"
            is DeleteTarget.OfTopic -> "Delete topic \"${target.topic.name}\"?"
        }
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete?") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = {
                    when (target) {
                        is DeleteTarget.OfChapter -> vm.deleteChapter(target.chapter)
                        is DeleteTarget.OfTopic -> vm.deleteTopic(target.topic)
                    }
                    deleteTarget = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ChapterCard(
    chapter: Chapter,
    topics: List<Topic>,
    onChapterChange: (Chapter) -> Unit,
    onEditChapter: () -> Unit,
    onDeleteChapter: () -> Unit,
    onAddTopic: () -> Unit,
    onTopicChange: (Topic) -> Unit,
    onEditTopic: (Topic) -> Unit,
    onDeleteTopic: (Topic) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = chapter.isCompleted, onCheckedChange = { onChapterChange(chapter.copy(isCompleted = it)) })
                Text(chapter.name, modifier = Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                IconButton(onClick = onEditChapter) { Icon(Icons.Filled.Edit, contentDescription = "Edit ${chapter.name}") }
                IconButton(onClick = onDeleteChapter) { Icon(Icons.Filled.Delete, contentDescription = "Delete ${chapter.name}") }
            }
            topics.forEach { topic ->
                Row(modifier = Modifier.padding(start = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = topic.isCompleted, onCheckedChange = { onTopicChange(topic.copy(isCompleted = it)) })
                    Text(
                        topic.name,
                        modifier = Modifier.weight(1f).clickable { onEditTopic(topic) },
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { onDeleteTopic(topic) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete topic ${topic.name}") }
                }
            }
            TextButton(onClick = onAddTopic, modifier = Modifier.padding(start = 24.dp)) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text(" Add topic")
            }
        }
    }
}

@Composable
private fun NameDialog(
    title: String,
    label: String,
    initial: String,
    existing: List<String>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf(initial) }
    var triedSave by remember { mutableStateOf(false) }
    val trimmed = name.trim()
    val problem = when {
        trimmed.isEmpty() -> "Please enter a name"
        existing.any { it.equals(trimmed, ignoreCase = true) } -> "This name already exists here"
        else -> null
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 60) name = it },
                label = { Text(label) },
                singleLine = true,
                isError = triedSave && problem != null,
                supportingText = { if (triedSave && problem != null) Text(problem) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                triedSave = true
                if (problem == null) onSave(trimmed)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
