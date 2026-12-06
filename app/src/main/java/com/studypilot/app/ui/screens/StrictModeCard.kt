package com.studypilot.app.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.studypilot.app.domain.StrictLogic
import com.studypilot.app.guard.StrictMode
import kotlinx.coroutines.delay

@Composable
fun StrictModeCard(accessibilityOn: Boolean) {
    val context = LocalContext.current
    StrictMode.init(context)
    var on by remember { mutableStateOf(StrictMode.isOn(context)) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var phrase by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            now = SystemClock.elapsedRealtime()
            delay(500)
        }
    }
    val cooldownUntil by StrictMode.cooldownUntil.collectAsStateWithLifecycle()
    val unlockedUntil by StrictMode.unlockedUntil.collectAsStateWithLifecycle()
    val locked = StrictMode.isLocked()
    val cooldownStarted = cooldownUntil > 0
    val cooldownLeft = StrictLogic.cooldownLeftSeconds(now, cooldownUntil)
    val unlockedMinutes = if (unlockedUntil > now) ((unlockedUntil - now + 59_999) / 60_000).toInt() else 0
    val status = when {
        !on -> "Off."
        !accessibilityOn -> "On, but it only works while the accessibility service is on."
        unlockedMinutes > 0 -> "Emergency unlock is active."
        locked -> "Locked right now: Pause, Reset and your guard settings are frozen."
        else -> "Ready. It locks when a guarded focus session is running."
    }

    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Strict Mode", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "During a guarded focus session (timer running in a focus phase, with Block apps during focus sessions on): Pause and Reset are locked, your app lists and guard settings are frozen, and the Settings app and the package installer are blocked. A determined person can still get around it, for example by restarting the phone.",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = on, enabled = !locked, onCheckedChange = { on = it; StrictMode.setOn(context, it) })
            }
            Spacer(Modifier.height(6.dp))
            Text(status, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            if (on) {
                Spacer(Modifier.height(10.dp))
                Text("Emergency unlock", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (unlockedMinutes > 0) {
                    Text(
                        "Active for about $unlockedMinutes more minutes. Blocking and Strict locks are paused.",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (!cooldownStarted) {
                    Text(
                        "Wait ${StrictLogic.COOLDOWN_SECONDS} seconds, then type ${StrictLogic.PHRASE}. It pauses blocking for ${StrictLogic.UNLOCK_MINUTES} minutes and is counted for your distraction report.",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = { phrase = ""; StrictMode.startCooldown() }) { Text("Start emergency unlock") }
                } else {
                    Text(
                        if (cooldownLeft > 0) "Wait ${cooldownLeft}s. Take a breath and think about whether you really need this."
                        else "Type ${StrictLogic.PHRASE} to confirm.",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = phrase, onValueChange = { phrase = it }, label = { Text("Type ${StrictLogic.PHRASE}") },
                        singleLine = true, enabled = cooldownLeft == 0, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { StrictMode.confirmUnlock(context); phrase = "" },
                        enabled = StrictLogic.canConfirm(phrase, now, cooldownUntil)
                    ) { Text("Confirm emergency unlock") }
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(onClick = { StrictMode.cancelCooldown(); phrase = "" }) { Text("Cancel") }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Emergency unlocks used so far: ${StrictMode.emergencyCount(context)}",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
