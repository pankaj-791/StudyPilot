package com.studypilot.app.ui.screens

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Attachment
import com.studypilot.app.data.AttachmentStore
import com.studypilot.app.data.Note
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NoteEditorViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val database = StudyPilotDatabase.get(app)
    private val dao = database.noteDao()
    private val attachmentDao = database.attachmentDao()
    private val noteId: Long = handle.get<Long>("noteId") ?: -1L
    private var original: Note? = null
    private var createdHere = false
    private val currentId = MutableStateFlow(noteId)

    val isNew: Boolean = noteId == -1L
    var loaded by mutableStateOf(isNew)
        private set
    var notFound by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set
    var attachError by mutableStateOf<String?>(null)
    var title by mutableStateOf("")
    var content by mutableStateOf(TextFieldValue(""))
    var subjectId by mutableStateOf<Long?>(null)
    var isFavorite by mutableStateOf(false)

    val subjects: StateFlow<List<Subject>> = database.subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val attachments: StateFlow<List<Attachment>> = currentId
        .flatMapLatest { id -> if (id == -1L) flowOf(emptyList()) else attachmentDao.observeForNote(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        if (!isNew) {
            viewModelScope.launch {
                val note = dao.getById(noteId)
                if (note == null) {
                    notFound = true
                } else {
                    original = note
                    title = note.title
                    content = TextFieldValue(note.content)
                    subjectId = note.subjectId
                    isFavorite = note.isFavorite
                }
                loaded = true
            }
        }
    }

    private suspend fun ensureSaved(): Long {
        original?.let { return it.id }
        val now = System.currentTimeMillis()
        val note = Note(subjectId = subjectId, title = title.trim(), content = content.text, isFavorite = isFavorite, createdAt = now, updatedAt = now)
        val id = dao.insert(note)
        original = note.copy(id = id)
        createdHere = true
        currentId.value = id
        return id
    }

    suspend fun save() {
        if (!loaded) return
        val now = System.currentTimeMillis()
        val base = original
        if (base == null) {
            if (title.isBlank() && content.text.isBlank()) return
            ensureSaved()
            return
        }
        val blank = title.isBlank() && content.text.isBlank()
        if (createdHere && blank && attachmentDao.getForNote(base.id).isEmpty()) {
            dao.delete(base)
            original = null
            return
        }
        val unchanged = base.title == title.trim() && base.content == content.text && base.subjectId == subjectId && base.isFavorite == isFavorite
        if (!unchanged) {
            val updated = base.copy(title = title.trim(), content = content.text, subjectId = subjectId, isFavorite = isFavorite, updatedAt = now)
            dao.update(updated)
            original = updated
        }
    }

    suspend fun delete() {
        val note = original ?: return
        val files = attachmentDao.getForNote(note.id)
        dao.delete(note)
        files.forEach { AttachmentStore.deleteFile(getApplication(), it.storedName) }
    }

    fun addAttachment(uri: Uri) {
        viewModelScope.launch {
            busy = true
            try {
                val id = ensureSaved()
                val copied = withContext(Dispatchers.IO) { AttachmentStore.copyIn(getApplication(), uri) }
                attachmentDao.insert(
                    Attachment(noteId = id, displayName = copied.name, mimeType = copied.mime, storedName = copied.storedName, sizeBytes = copied.size, createdAt = System.currentTimeMillis())
                )
            } catch (e: Exception) {
                attachError = "Could not add the file: ${e.message ?: "unknown error"}"
            } finally {
                busy = false
            }
        }
    }

    fun removeAttachment(attachment: Attachment) {
        viewModelScope.launch {
            try {
                attachmentDao.delete(attachment)
                AttachmentStore.deleteFile(getApplication(), attachment.storedName)
            } catch (e: Exception) {
                attachError = "Could not remove the file: ${e.message ?: "unknown error"}"
            }
        }
    }
}
