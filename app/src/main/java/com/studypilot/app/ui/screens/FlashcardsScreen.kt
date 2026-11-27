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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.studypilot.app.data.Flashcard
import com.studypilot.app.data.Subject
import com.studypilot.app.domain.Leitner
import java.time.LocalDate

@Composable
fun FlashcardsScreen(onBack: () -> Unit, onReview: (Long) -> Unit, vm: FlashcardsViewModel = viewModel()) {
    val cards by vm.cards.collectAsStateWithLifecycle()
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Flashcard?>(null) }
    var toDelete by remember { mutableStateOf<Flashcard?>(null) }
    val today = LocalDate.now().toEpochDay()
    val list = cards
    val errorText = error
    val subjectById = subjects.associateBy { it.id }
    val dueCount = list?.count { Leitner.isDue(it.dueEpochDay, today) } ?: 0

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text("Flashcards", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }
            Text("${list?.size ?: 0} cards, $dueCount due today", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { onReview(filter ?: -1L) }, enabled = dueCount > 0, modifier = Modifier.fillMaxWidth()) {
                Text(if (dueCount > 0) "Review $dueCount due" else "Nothing due right now")
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = filter == null, onClick = { vm.setFilter(null) }, label = { Text("All") }) }
                items(subjects, key = { it.id }) { s ->
                    FilterChip(selected = filter == s.id, onClick = { vm.setFilter(if (filter == s.id) null else s.id) }, label = { Text(s.name) })
                }
            }
            Spacer(Modifier.height(12.dp))
            if (errorText != null) {
                MessageCard(errorText, "Dismiss") { vm.clearError() }
                Spacer(Modifier.height(12.dp))
            }
            when {
                list == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                list.isEmpty() -> MessageCard(
                    if (filter == null) "No flashcards yet. Tap New card to make your first one." else "No flashcards for this subject yet.",
                    null
                ) {}
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
                    items(list, key = { it.id }) { card ->
                        FlashcardRow(card, card.subjectId?.let { subjectById[it] }, today, onClick = { editing = card }, onDelete = { toDelete = card })
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { creating = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("New card") }
        )
    }

    if (creating || editing != null) {
        CardDialog(
            existing = editing,
            subjects = subjects,
            defaultSubject = filter,
            onDismiss = { creating = false; editing = null },
            onSave = { subjectId, front, back ->
                vm.save(editing, subjectId, front, back)
                creating = false
                editing = null
            }
        )
    }
    toDelete?.let { card ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete this flashcard?") },
            text = { Text("This cannot be undone.") },
            confirmButton = { TextButton(onClick = { vm.delete(card); toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FlashcardRow(card: Flashcard, subject: Subject?, today: Long, onClick: () -> Unit, onDelete: () -> Unit) {
    val dueText = if (Leitner.isDue(card.dueEpochDay, today)) "Due now" else "Due in ${card.dueEpochDay - today}d"
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(card.front, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(card.back, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (subject != null) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(Color(subject.colorArgb)))
                        Spacer(Modifier.width(6.dp))
                        Text(subject.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(10.dp))
                    }
                    Text("Level ${card.box + 1} of ${Leitner.MAX_BOX + 1} - $dueText", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete flashcard") }
        }
    }
}

@Composable
private fun CardDialog(
    existing: Flashcard?,
    subjects: List<Subject>,
    defaultSubject: Long?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String) -> Unit
) {
    var front by remember { mutableStateOf(existing?.front ?: "") }
    var back by remember { mutableStateOf(existing?.back ?: "") }
    var subjectId by remember { mutableStateOf(if (existing != null) existing.subjectId else defaultSubject) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New flashcard" else "Edit flashcard") },
        text = {
            Column {
                OutlinedTextField(value = front, onValueChange = { if (it.length <= 300) front = it }, label = { Text("Front (question)") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = back, onValueChange = { if (it.length <= 600) back = it }, label = { Text("Back (answer)") }, maxLines = 6, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = subjectId == null, onClick = { subjectId = null }, label = { Text("No subject") }) }
                    items(subjects, key = { it.id }) { s ->
                        FilterChip(selected = subjectId == s.id, onClick = { subjectId = s.id }, label = { Text(s.name) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = front.isNotBlank() && back.isNotBlank(), onClick = { onSave(subjectId, front, back) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
