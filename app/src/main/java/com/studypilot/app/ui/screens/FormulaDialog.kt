package com.studypilot.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studypilot.app.data.Formula
import com.studypilot.app.data.Subject
import com.studypilot.app.domain.FormulaSymbols

private const val MAX_FORMULA = 200

@Composable
fun FormulaDialog(
    existing: Formula?,
    subjects: List<Subject>,
    defaultSubject: Long?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, String) -> Unit
) {
    val startText = existing?.expression ?: ""
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var expression by remember { mutableStateOf(TextFieldValue(startText, TextRange(startText.length))) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var subjectId by remember { mutableStateOf(if (existing != null) existing.subjectId else defaultSubject) }
    val pick: (String) -> Unit = { symbol -> expression = FormulaSymbols.insert(expression, symbol, MAX_FORMULA) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New formula" else "Edit formula") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = name, onValueChange = { if (it.length <= 60) name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = expression,
                    onValueChange = { if (it.text.length <= MAX_FORMULA) expression = it },
                    label = { Text("Formula") },
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 18.sp),
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Text("Tap a symbol to add it at your cursor", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SymbolRow(FormulaSymbols.operators, pick)
                SymbolRow(FormulaSymbols.powers, pick)
                SymbolRow(FormulaSymbols.greek, pick)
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
            TextButton(enabled = name.isNotBlank() && expression.text.isNotBlank(), onClick = { onSave(subjectId, name, expression.text, notes) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SymbolRow(symbols: List<String>, onPick: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
        items(symbols) { symbol ->
            FilledTonalButton(
                onClick = { onPick(symbol) },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.width(44.dp).height(40.dp)
            ) { Text(symbol, fontSize = 18.sp, maxLines = 1) }
        }
    }
}
