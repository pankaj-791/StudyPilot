package com.studypilot.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.domain.NoteFormatter
import com.studypilot.app.ui.theme.Gold
import kotlinx.coroutines.launch

@Composable
fun NoteEditorScreen(onBack: () -> Unit, vm: NoteEditorViewModel = viewModel()) {
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var preview by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    fun saveAndClose() {
        scope.launch {
            try {
                vm.save()
                onBack()
            } catch (e: Exception) {
                saveError = "Could not save the note: ${e.message ?: "unknown error"}"
            }
        }
    }
    BackHandler { saveAndClose() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().imePadding().padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { saveAndClose() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Save and go back") }
            Text(if (vm.isNew) "New note" else "Edit note", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            IconButton(onClick = { vm.isFavorite = !vm.isFavorite }) { Icon(if (vm.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder, contentDescription = "Favorite", tint = if (vm.isFavorite) Gold else MaterialTheme.colorScheme.onSurfaceVariant) }
            IconButton(onClick = { preview = !preview }) { Icon(if (preview) Icons.Filled.Edit else Icons.Filled.Visibility, contentDescription = if (preview) "Edit" else "Preview") }
            if (!vm.isNew) {
                IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Filled.Delete, contentDescription = "Delete note") }
            }
        }
        if (vm.notFound) {
            MessageCard("This note no longer exists.", "Go back") { onBack() }
        } else if (!vm.loaded) {
            CircularProgressIndicator()
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                saveError?.let {
                    MessageCard(it, "Leave without saving") { onBack() }
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedTextField(
                    value = vm.title,
                    onValueChange = { vm.title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(selected = vm.subjectId == null, onClick = { vm.subjectId = null }, label = { Text("No subject") })
                    }
                    items(subjects, key = { it.id }) { s ->
                        FilterChip(selected = vm.subjectId == s.id, onClick = { vm.subjectId = s.id }, label = { Text(s.name) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                AttachmentsSection(vm)
                if (preview) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        if (vm.content.text.isBlank()) {
                            Text("Nothing to preview yet.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text(NoteFormatter.render(vm.content.text), modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                } else {
                    Row {
                        IconButton(onClick = { vm.content = NoteFormatter.wrap(vm.content, "**") }) { Icon(Icons.Filled.FormatBold, contentDescription = "Bold") }
                        IconButton(onClick = { vm.content = NoteFormatter.wrap(vm.content, "*") }) { Icon(Icons.Filled.FormatItalic, contentDescription = "Italic") }
                        IconButton(onClick = { vm.content = NoteFormatter.toggleLinePrefix(vm.content, "# ") }) { Icon(Icons.Filled.Title, contentDescription = "Heading") }
                        IconButton(onClick = { vm.content = NoteFormatter.toggleLinePrefix(vm.content, "- ") }) { Icon(Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = "Bullet list") }
                    }
                    OutlinedTextField(
                        value = vm.content,
                        onValueChange = { vm.content = it },
                        placeholder = { Text("Write your note here") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 280.dp)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this note?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        try {
                            vm.delete()
                            onBack()
                        } catch (e: Exception) {
                            saveError = "Could not delete the note: ${e.message ?: "unknown error"}"
                        }
                    }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}
