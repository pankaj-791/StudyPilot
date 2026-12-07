package com.studypilot.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studypilot.app.domain.QuizScoring
import com.studypilot.app.ui.theme.studyColors

@Composable
fun QuizTakeScreen(onBack: () -> Unit, vm: QuizTakeViewModel = viewModel()) {
    val list = vm.questions
    val errorText = vm.error

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Quiz", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(8.dp))
        if (errorText != null) {
            MessageCard(errorText, "Dismiss") { vm.error = null }
            Spacer(Modifier.height(8.dp))
        }
        when {
            list == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            list.isEmpty() -> MessageCard("This quiz has no questions yet.", "Back") { onBack() }
            vm.index >= list.size -> {
                Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Quiz complete", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(8.dp))
                        Text("${vm.score} / ${list.size}  (${QuizScoring.percent(vm.score, list.size)}%)", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onBack) { Text("Done") }
                    }
                }
            }
            else -> {
                val question = list[vm.index]
                Text("Question ${vm.index + 1} of ${list.size}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(progress = { vm.index / list.size.toFloat() }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Text(question.text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(16.dp))
                    question.optionList().forEachIndexed { i, option ->
                        val container = when {
                            vm.checked && i == question.correctIndex -> MaterialTheme.studyColors.success.copy(alpha = 0.25f)
                            vm.checked && i == vm.selected -> MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
                            i == vm.selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            else -> MaterialTheme.colorScheme.surface
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { vm.select(i) },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = container)
                        ) {
                            Text("${'A' + i}.  $option", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(16.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    if (vm.checked) {
                        val right = vm.selected == question.correctIndex
                        Text(if (right) "Correct!" else "Not quite. The right answer is ${'A' + question.correctIndex}.", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = if (right) MaterialTheme.studyColors.success else MaterialTheme.colorScheme.error)
                        if (question.explanation.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(question.explanation, fontSize = 14.sp, textAlign = TextAlign.Start, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (!vm.checked) {
                    Button(onClick = { vm.check() }, enabled = vm.selected != null, modifier = Modifier.fillMaxWidth()) { Text("Check answer") }
                } else {
                    Button(onClick = { vm.next() }, modifier = Modifier.fillMaxWidth()) { Text(if (vm.index + 1 >= list.size) "Finish" else "Next question") }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
