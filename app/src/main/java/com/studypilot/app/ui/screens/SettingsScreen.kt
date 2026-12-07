package com.studypilot.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.studypilot.app.guard.GuardPermissions
import com.studypilot.app.ui.components.StudyPilotCard
import com.studypilot.app.ui.components.StudyPilotSectionHeader
import com.studypilot.app.ui.components.StudyPilotThemeSelector
import com.studypilot.app.ui.components.StudyPilotTopBar
import com.studypilot.app.ui.theme.Dimens
import com.studypilot.app.ui.theme.studyColors

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenGuard: () -> Unit,
    onOpenPicker: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenRewards: () -> Unit
) {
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
    val open: (Intent) -> Unit = { GuardPermissions.open(context, it) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {
        StudyPilotTopBar(title = "Settings", onBack = onBack)
        StudyPilotThemeSelector()
        StudyPilotSectionHeader("Focus Guard")
        StudyPilotCard {
            SettingsRow("Distracting apps", "Choose which apps to block", null, onOpenPicker)
            Divider()
            SettingsRow("Accessibility permission", "Lets StudyPilot notice which app opens", status.accessibility) { open(GuardPermissions.accessibilityIntent()) }
            Divider()
            SettingsRow("Display over other apps", "Needed for the block screen", status.overlay) { open(GuardPermissions.overlayIntent(context)) }
            Divider()
            SettingsRow("Notification permission", "Session and block alerts", status.notifications) { open(GuardPermissions.notificationIntent(context)) }
            Divider()
            SettingsRow("Usage access", "Backup way to see the open app", status.usageAccess) { open(GuardPermissions.usageAccessIntent(context)) }
        }
        StudyPilotSectionHeader("More")
        StudyPilotCard {
            SettingsRow("Focus Guard setup", "Strict Mode, practice blocking, tests", null, onOpenGuard)
            Divider()
            SettingsRow("Distraction report", "What was blocked and when", null, onOpenReport)
            Divider()
            SettingsRow("Rewards", "Level, XP and achievements", null, onOpenRewards)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Divider() {
    HorizontalDivider(color = MaterialTheme.studyColors.border)
}

@Composable
private fun SettingsRow(title: String, subtitle: String, enabled: Boolean?, onClick: () -> Unit) {
    Row(
        Modifier.clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (enabled == null) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val color = if (enabled) MaterialTheme.studyColors.success else MaterialTheme.colorScheme.error
            Box(Modifier.size(10.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
            Text(if (enabled) "Enabled" else "Permission required", style = MaterialTheme.typography.labelMedium, color = color)
        }
    }
}
