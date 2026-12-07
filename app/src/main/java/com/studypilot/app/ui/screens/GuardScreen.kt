package com.studypilot.app.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studypilot.app.guard.DetectionTest
import com.studypilot.app.guard.GuardPermissions
import com.studypilot.app.guard.InstalledApps
import com.studypilot.app.guard.appLabel
import com.studypilot.app.ui.theme.studyColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GuardScreen(onBack: () -> Unit, onOpenPicker: () -> Unit, onOpenReport: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var status by remember { mutableStateOf(GuardPermissions.read(context)) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) status = GuardPermissions.read(context)
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val test by DetectionTest.state.collectAsStateWithLifecycle()
    var appCount by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        appCount = withContext(Dispatchers.IO) { InstalledApps.countLaunchable(context) }
    }
    val ready = listOf(status.usageAccess, status.accessibility, status.overlay, status.notifications).count { it }
    val open: (Intent) -> Unit = { GuardPermissions.open(context, it) }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Focus Guard", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(8.dp))
        MessageCard("Nothing is blocked yet. This step only sets up permissions and checks that StudyPilot can tell which app is open. Blocking comes in the next phase. Everything stays on your phone.", null) {}
        Spacer(Modifier.height(12.dp))
        Text("$ready of 4 required permissions ready", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))

        PermissionCard(
            "Usage access",
            "Lets StudyPilot ask Android which app was opened recently, so it can spot distracting apps.",
            status.usageAccess, false, "Open usage access settings"
        ) { open(GuardPermissions.usageAccessIntent(context)) }
        PermissionCard(
            "Accessibility service",
            "Lets StudyPilot notice the moment you open another app. In this version it only receives app-opened events. It does not read your screen, messages or passwords. In the list, choose StudyPilot Focus Guard and switch it on.",
            status.accessibility, false, "Open accessibility settings"
        ) { open(GuardPermissions.accessibilityIntent()) }
        if (!status.accessibility) {
            Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Switch is greyed out?", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Android blocks accessibility for apps installed from outside the Play Store until you allow it. Open App info, tap the three dots at the top right, choose Allow restricted settings, confirm with your lock screen, then go back and switch the service on.",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { open(GuardPermissions.appInfoIntent(context)) }) { Text("Open App info") }
                }
            }
        }
        PermissionCard(
            "Display over other apps",
            "Needed later to show the block screen on top of a distracting app.",
            status.overlay, false, "Open overlay settings"
        ) { open(GuardPermissions.overlayIntent(context)) }
        PermissionCard(
            "Notifications",
            "Lets StudyPilot tell you when a session ends or when something was blocked.",
            status.notifications, false, "Open notification settings"
        ) { open(GuardPermissions.notificationIntent(context)) }
        PermissionCard(
            "Battery: unrestricted",
            "Stops Android from putting StudyPilot to sleep while Focus Guard is running. Choose StudyPilot in the list and set it to Don't optimize.",
            status.batteryUnrestricted, true, "Open battery settings"
        ) { open(GuardPermissions.batteryIntent()) }

        Spacer(Modifier.height(8.dp))
        Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                Text("Detection test", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tap the button, then switch to another app (for example Chrome or Settings), use it for a few seconds, and come back. StudyPilot listens for ${DetectionTestSeconds} seconds.",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { DetectionTest.start(context) }, enabled = !test.running) {
                    Text(if (test.running) "Listening... ${test.secondsLeft}s left" else "Run detection test")
                }
                if (test.running || test.finished) {
                    Spacer(Modifier.height(10.dp))
                    val usage = test.usageSeen.filter { it != context.packageName }
                    val accessibility = test.accessibilitySeen.filter { it != context.packageName }
                    SeenList("Usage access saw", usage, if (status.usageAccess) "no other app yet" else "not available (permission missing)", context)
                    Spacer(Modifier.height(6.dp))
                    SeenList("Accessibility saw", accessibility, if (status.accessibility) "no other app yet" else "not available (service not enabled)", context)
                    if (test.finished) {
                        Spacer(Modifier.height(8.dp))
                        val verdict = when {
                            usage.isNotEmpty() && accessibility.isNotEmpty() -> "Both methods work on your phone."
                            usage.isNotEmpty() -> "Only usage access worked. Check the accessibility service above."
                            accessibility.isNotEmpty() -> "Only the accessibility service worked. Check usage access above."
                            else -> "Neither method saw another app. Did you switch to a different app during the test? If yes, check the permissions above."
                        }
                        Text(verdict, fontWeight = FontWeight.SemiBold, color = if (usage.isNotEmpty() && accessibility.isNotEmpty()) MaterialTheme.studyColors.success else MaterialTheme.studyColors.warning)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            appCount?.let { "StudyPilot can see $it launchable apps on this phone." } ?: "Counting apps...",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onOpenPicker) { Text("Choose apps to guard") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onOpenReport) { Text("Distraction report") }
        Spacer(Modifier.height(12.dp))
        StrictModeCard(status.accessibility)
        Spacer(Modifier.height(12.dp))
        FocusBlockSwitchCard(status.accessibility)
        Spacer(Modifier.height(12.dp))
        PracticeBlockCard(status.accessibility)
        Spacer(Modifier.height(32.dp))
    }
}

private const val DetectionTestSeconds = 15

@Composable
private fun PermissionCard(title: String, why: String, granted: Boolean, optional: Boolean, buttonLabel: String, onOpen: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (optional) "$title (optional)" else title,
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(if (granted) "Ready" else "Not set", fontWeight = FontWeight.SemiBold, color = if (granted) MaterialTheme.studyColors.success else MaterialTheme.studyColors.warning)
            }
            Spacer(Modifier.height(4.dp))
            Text(why, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            if (granted) {
                OutlinedButton(onClick = onOpen) { Text("Review") }
            } else {
                Button(onClick = onOpen) { Text(buttonLabel) }
            }
        }
    }
}

@Composable
private fun SeenList(title: String, packages: List<String>, emptyText: String, context: Context) {
    Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    if (packages.isEmpty()) {
        Text(emptyText, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        packages.forEach { pkg ->
            Text("${appLabel(context, pkg)}  ($pkg)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
