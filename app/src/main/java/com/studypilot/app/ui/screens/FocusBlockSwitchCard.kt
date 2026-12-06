package com.studypilot.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studypilot.app.focus.FocusEngine
import com.studypilot.app.guard.GuardSettings
import com.studypilot.app.guard.StrictMode

@Composable
fun FocusBlockSwitchCard(accessibilityOn: Boolean) {
    val context = LocalContext.current
    var on by remember { mutableStateOf(GuardSettings.readBlockDuringFocus(context)) }
    val focus by FocusEngine.state.collectAsStateWithLifecycle()
    val activeNow = on && accessibilityOn && focus.running && focus.phase.name == "FOCUS"
    val status = when {
        !on -> "Off. Focus sessions will not block anything."
        !accessibilityOn -> "On, but the accessibility service is off, so nothing can be blocked."
        activeNow -> "Blocking is active right now."
        else -> "Ready. Blocking starts when you start a focus session and stops when you pause, take a break or reset."
    }
    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Block apps during focus sessions", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "Uses the mode chosen in Practice blocking below: Block list or Allow list only.",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = on, enabled = !StrictMode.isLocked(), onCheckedChange = { on = it; GuardSettings.saveBlockDuringFocus(context, it) })
            }
            Spacer(Modifier.height(6.dp))
            Text(status, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
