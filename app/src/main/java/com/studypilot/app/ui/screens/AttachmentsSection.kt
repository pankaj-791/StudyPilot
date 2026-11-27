package com.studypilot.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studypilot.app.data.Attachment
import com.studypilot.app.data.AttachmentStore

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format("%.1f MB", bytes / 1048576.0)
}

@Composable
fun AttachmentsSection(vm: NoteEditorViewModel) {
    val attachments by vm.attachments.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var toRemove by remember { mutableStateOf<Attachment?>(null) }
    var openError by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.addAttachment(uri)
    }

    fun open(a: Attachment) {
        try {
            val file = AttachmentStore.fileFor(context, a.storedName)
            if (!file.exists()) {
                openError = "The file is missing from this phone."
                return
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, a.mimeType)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            openError = "No app on your phone can open this type of file."
        } catch (e: Exception) {
            openError = "Could not open the file: ${e.message ?: "unknown error"}"
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Attachments (${attachments.size})", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }, enabled = !vm.busy) {
                Icon(Icons.Filled.AttachFile, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (vm.busy) "Adding..." else "Add file")
            }
        }
        vm.attachError?.let {
            Spacer(Modifier.height(8.dp))
            MessageCard(it, "Dismiss") { vm.attachError = null }
        }
        openError?.let {
            Spacer(Modifier.height(8.dp))
            MessageCard(it, "Dismiss") { openError = null }
        }
        attachments.forEach { a ->
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth().clickable { open(a) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 0.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when {
                            a.mimeType.startsWith("image/") -> Icons.Filled.Image
                            a.mimeType == "application/pdf" -> Icons.Filled.PictureAsPdf
                            else -> Icons.Filled.Description
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.displayName, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(formatSize(a.sizeBytes), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { toRemove = a }) { Icon(Icons.Filled.Close, contentDescription = "Remove file") }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    toRemove?.let { a ->
        AlertDialog(
            onDismissRequest = { toRemove = null },
            title = { Text("Remove this file?") },
            text = { Text("${a.displayName} will be deleted from the note and from this phone's StudyPilot storage. Your original file is not touched.") },
            confirmButton = { TextButton(onClick = { vm.removeAttachment(a); toRemove = null }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { toRemove = null }) { Text("Cancel") } }
        )
    }
}
