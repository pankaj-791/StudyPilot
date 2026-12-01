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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.data.Note
import com.studypilot.app.data.Subject
import com.studypilot.app.domain.NoteFormatter
import com.studypilot.app.ui.theme.Gold
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val NoteDateFormat = DateTimeFormatter.ofPattern("d MMM")

@Composable
fun NotesScreen(onOpenNote: (Long) -> Unit, onOpenFlashcards: () -> Unit, onOpenQuizzes: () -> Unit, onOpenFormulas: () -> Unit, vm: NotesViewModel = viewModel()) {
    val notes by vm.notes.collectAsStateWithLifecycle()
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val subjectFilter by vm.subjectFilter.collectAsStateWithLifecycle()
    val favoritesOnly by vm.favoritesOnly.collectAsStateWithLifecycle()
    val hasAnyNotes by vm.hasAnyNotes.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val list = notes
    val errorText = error
    val subjectById = subjects.associateBy { it.id }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("Notes", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("Your study notes", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { androidx.compose.material3.OutlinedButton(onClick = onOpenFlashcards, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Flashcards", maxLines = 1) }; androidx.compose.material3.OutlinedButton(onClick = onOpenQuizzes, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Quizzes", maxLines = 1) }; androidx.compose.material3.OutlinedButton(onClick = onOpenFormulas, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Formulas", maxLines = 1) } }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { vm.setQuery(it) },
                placeholder = { Text("Search notes") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { vm.setQuery("") }) { Icon(Icons.Filled.Close, contentDescription = "Clear search") }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = subjectFilter == null && !favoritesOnly, onClick = { vm.clearFilters() }, label = { Text("All") })
                }
                item {
                    FilterChip(selected = favoritesOnly, onClick = { vm.setFavoritesOnly(!favoritesOnly) }, label = { Text("Favorites") })
                }
                items(subjects, key = { it.id }) { s ->
                    FilterChip(selected = subjectFilter == s.id, onClick = { vm.setSubjectFilter(if (subjectFilter == s.id) null else s.id) }, label = { Text(s.name) })
                }
            }
            Spacer(Modifier.height(12.dp))
            if (errorText != null) {
                MessageCard(errorText, "Dismiss") { vm.clearError() }
                Spacer(Modifier.height(12.dp))
            }
            when {
                list == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                list.isEmpty() -> MessageCard(
                    if (hasAnyNotes) "No notes match your search or filters." else "No notes yet. Tap New note to write your first one.",
                    null
                ) {}
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(list, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            subject = note.subjectId?.let { subjectById[it] },
                            onClick = { onOpenNote(note.id) },
                            onToggleFavorite = { vm.toggleFavorite(note) }
                        )
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { onOpenNote(-1L) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("New note") }
        )
    }
}

@Composable
private fun NoteCard(note: Note, subject: Subject?, onClick: () -> Unit, onToggleFavorite: () -> Unit) {
    val preview = NoteFormatter.render(note.content).text.replace("\n", " ").take(140)
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(note.title.ifBlank { "Untitled" }, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (preview.isNotBlank()) {
                    Text(preview, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (subject != null) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(Color(subject.colorArgb)))
                        Spacer(Modifier.width(6.dp))
                        Text(subject.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(Instant.ofEpochMilli(note.updatedAt).atZone(ZoneId.systemDefault()).toLocalDate().format(NoteDateFormat), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (note.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = if (note.isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (note.isFavorite) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
