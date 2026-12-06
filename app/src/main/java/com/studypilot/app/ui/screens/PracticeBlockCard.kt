package com.studypilot.app.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studypilot.app.domain.GuardMode
import com.studypilot.app.guard.GuardLists
import com.studypilot.app.guard.GuardSession
import com.studypilot.app.guard.GuardSettings
import com.studypilot.app.guard.StrictMode
import com.studypilot.app.guard.appLabel
import kotlinx.coroutines.delay

private const val PracticeSeconds = 120

@Composable
fun PracticeBlockCard(accessibilityOn: Boolean) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(GuardSettings.readMode(context)) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = SystemClock.elapsedRealtime()
            delay(500)
        }
    }
    val testUntil by GuardSession.testUntil.collectAsStateWithLifecycle()
    val blocked by GuardSession.blockedCount.collectAsStateWithLifecycle()
    val lastBlocked by GuardSession.lastBlocked.collectAsStateWithLifecycle()
    val secondsLeft = ((testUntil - now + 999) / 1000).coerceAtLeast(0).toInt()
    val running = secondsLeft > 0
    val marks = GuardLists.read(context)

    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Text("Practice blocking", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(
                "Try blocking for 2 minutes before it is tied to focus sessions. Start the practice, then open an app. You should be sent to the home screen and see a Stay focused screen.",
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == GuardMode.BLOCK_LIST, onClick = { if (!StrictMode.isLocked()) { mode = GuardMode.BLOCK_LIST; GuardSettings.saveMode(context, mode) } }, label = { Text("Block list") })
                FilterChip(selected = mode == GuardMode.ALLOW_LIST, onClick = { if (!StrictMode.isLocked()) { mode = GuardMode.ALLOW_LIST; GuardSettings.saveMode(context, mode) } }, label = { Text("Allow list only") })
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (mode == GuardMode.BLOCK_LIST) "Only apps marked Block are stopped. Everything else opens normally."
                else "Every app is stopped except apps marked Allow, your home screen, keyboards, phone calls and Settings.",
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (mode == GuardMode.BLOCK_LIST && marks.block.isEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Your block list is empty. Choose apps first, or nothing will be blocked.", fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
            }
            if (mode == GuardMode.ALLOW_LIST && marks.allow.isEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Your allow list is empty. Nearly every app will be blocked.", fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(8.dp))
            if (!accessibilityOn) {
                Text("Turn on the accessibility service above first.", fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(4.dp))
            }
            Button(
                onClick = { if (running) GuardSession.stopTest() else GuardSession.startTest(PracticeSeconds) },
                enabled = accessibilityOn
            ) {
                Text(if (running) "Stop practice (${secondsLeft}s left)" else "Practice blocking for 2 minutes")
            }
            if (running || blocked > 0) {
                Spacer(Modifier.height(8.dp))
                Text("Blocked so far: $blocked", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                lastBlocked?.let {
                    Text("Last blocked: ${appLabel(context, it)}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
