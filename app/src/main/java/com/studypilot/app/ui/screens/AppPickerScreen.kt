package com.studypilot.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studypilot.app.domain.AppEntry
import com.studypilot.app.domain.AppMark
import com.studypilot.app.domain.AppPickerLogic
import com.studypilot.app.domain.MarkSets
import com.studypilot.app.guard.AppLister
import com.studypilot.app.guard.GuardLists
import com.studypilot.app.guard.StrictMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppPickerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppEntry>?>(null) }
    var marks by remember { mutableStateOf(GuardLists.read(context)) }
    var query by remember { mutableStateOf("") }
    var view by remember { mutableStateOf<AppMark?>(null) }
    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { AppLister.launchable(context) }
    }
    fun update(new: MarkSets) {
        if (StrictMode.isLocked()) return
        marks = new
        GuardLists.save(context, new)
    }
    val all = apps

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Apps to guard", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        Text(
            "Block = Focus Guard will stop this app during a focus session. Allow = stays usable. Neutral = not on any list. Nothing is blocked yet; blocking comes in the next phase. Your choices are saved on this phone.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (StrictMode.isLocked()) {
            Text("Strict Mode is on: your lists are locked during this focus session.", fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${marks.block.size} blocked, ${marks.allow.size} always allowed",
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        OutlinedButton(onClick = { all?.let { update(AppPickerLogic.addSuggested(marks, it)) } }, enabled = all != null) {
            Text("Add common distracting apps I have installed")
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it }, label = { Text("Search apps") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
            FilterChip(selected = view == null, onClick = { view = null }, label = { Text("All") })
            FilterChip(selected = view == AppMark.BLOCK, onClick = { view = AppMark.BLOCK }, label = { Text("Blocked") })
            FilterChip(selected = view == AppMark.ALLOW, onClick = { view = AppMark.ALLOW }, label = { Text("Allowed") })
        }
        if (all == null) {
            Text("Loading apps...", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val shown = AppPickerLogic.filter(AppPickerLogic.filterByMark(all, marks, view), query)
            if (shown.isEmpty()) {
                Text("No apps match.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(Modifier.weight(1f)) {
                    items(shown, key = { it.packageName }) { app ->
                        AppRow(app, marks.markOf(app.packageName)) { m ->
                            update(AppPickerLogic.setMark(marks, app.packageName, m))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppRow(app: AppEntry, mark: AppMark, onMark: (AppMark) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(app.label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
        Text(app.packageName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mark == AppMark.NONE, onClick = { onMark(AppMark.NONE) }, label = { Text("Neutral") })
            FilterChip(selected = mark == AppMark.BLOCK, onClick = { onMark(AppMark.BLOCK) }, label = { Text("Block") })
            FilterChip(selected = mark == AppMark.ALLOW, onClick = { onMark(AppMark.ALLOW) }, label = { Text("Allow") })
        }
    }
}
