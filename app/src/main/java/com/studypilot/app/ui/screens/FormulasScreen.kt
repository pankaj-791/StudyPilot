package com.studypilot.app.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.data.Formula
import com.studypilot.app.data.Subject
import com.studypilot.app.ui.theme.Gold

@Composable
fun FormulasScreen(onBack: () -> Unit, vm: FormulasViewModel = viewModel()) {
    val formulas by vm.formulas.collectAsStateWithLifecycle()
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val subjectFilter by vm.subjectFilter.collectAsStateWithLifecycle()
    val favoritesOnly by vm.favoritesOnly.collectAsStateWithLifecycle()
    val hasAny by vm.hasAny.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Formula?>(null) }
    var toDelete by remember { mutableStateOf<Formula?>(null) }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val list = formulas
    val errorText = error
    val subjectById = subjects.associateBy { it.id }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text("Formulas", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { vm.setQuery(it) },
                placeholder = { Text("Search formulas") },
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
                item { FilterChip(selected = subjectFilter == null && !favoritesOnly, onClick = { vm.clearFilters() }, label = { Text("All") }) }
                item { FilterChip(selected = favoritesOnly, onClick = { vm.setFavoritesOnly(!favoritesOnly) }, label = { Text("Favorites") }) }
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
                list == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                list.isEmpty() && !hasAny -> MessageCard("No formulas yet. Add your own, or start with a set of common maths and physics formulas.", "Add starter formulas") { vm.addStarter() }
                list.isEmpty() -> MessageCard("No formulas match your search or filters.", null) {}
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
                    items(list, key = { it.id }) { f ->
                        FormulaCard(
                            formula = f,
                            subject = f.subjectId?.let { subjectById[it] },
                            onClick = { editing = f },
                            onCopy = {
                                clipboard.setText(AnnotatedString(f.expression))
                                Toast.makeText(context, "Formula copied", Toast.LENGTH_SHORT).show()
                            },
                            onToggleFavorite = { vm.toggleFavorite(f) },
                            onDelete = { toDelete = f }
                        )
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { creating = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("New formula") }
        )
    }

    if (creating || editing != null) {
        FormulaDialog(
            existing = editing,
            subjects = subjects,
            defaultSubject = subjectFilter,
            onDismiss = { creating = false; editing = null },
            onSave = { subjectId, name, expression, notes ->
                vm.save(editing, subjectId, name, expression, notes)
                creating = false
                editing = null
            }
        )
    }
    toDelete?.let { f ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete this formula?") },
            text = { Text("\"${f.name}\" will be deleted. This cannot be undone.") },
            confirmButton = { TextButton(onClick = { vm.delete(f); toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FormulaCard(formula: Formula, subject: Subject?, onClick: () -> Unit, onCopy: () -> Unit, onToggleFavorite: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 4.dp)) {
            Text(formula.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            Text(formula.expression, fontSize = 19.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 12.dp))
            if (formula.notes.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(formula.notes, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 12.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (subject != null) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color(subject.colorArgb)))
                    Spacer(Modifier.width(6.dp))
                    Text(subject.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onCopy) { Icon(Icons.Filled.ContentCopy, contentDescription = "Copy formula") }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (formula.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = if (formula.isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (formula.isFavorite) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete formula") }
            }
        }
    }
}

@Composable
private fun FormulaDialog(
    existing: Formula?,
    subjects: List<Subject>,
    defaultSubject: Long?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var expression by remember { mutableStateOf(existing?.expression ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var subjectId by remember { mutableStateOf(if (existing != null) existing.subjectId else defaultSubject) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New formula" else "Edit formula") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { if (it.length <= 60) name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = expression, onValueChange = { if (it.length <= 200) expression = it }, label = { Text("Formula") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = notes, onValueChange = { if (it.length <= 300) notes = it }, label = { Text("Notes (optional)") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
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
            TextButton(enabled = name.isNotBlank() && expression.isNotBlank(), onClick = { onSave(subjectId, name, expression, notes) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
