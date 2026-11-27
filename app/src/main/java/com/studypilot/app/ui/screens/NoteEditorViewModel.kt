package com.studypilot.app.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Note
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteEditorViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val dao = StudyPilotDatabase.get(app).noteDao()
    private val noteId: Long = handle.get<Long>("noteId") ?: -1L
    private var original: Note? = null

    val isNew: Boolean = noteId == -1L
    var loaded by mutableStateOf(isNew)
        private set
    var notFound by mutableStateOf(false)
        private set
    var title by mutableStateOf("")
    var content by mutableStateOf(TextFieldValue(""))
    var subjectId by mutableStateOf<Long?>(null)
    var isFavorite by mutableStateOf(false)

    val subjects: StateFlow<List<Subject>> = StudyPilotDatabase.get(app).subjectDao().observeAll()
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

    suspend fun save() {
        if (!loaded) return
        val now = System.currentTimeMillis()
        val base = original
        if (base == null) {
            if (title.isBlank() && content.text.isBlank()) return
            dao.insert(Note(subjectId = subjectId, title = title.trim(), content = content.text, isFavorite = isFavorite, createdAt = now, updatedAt = now))
        } else {
            val unchanged = base.title == title.trim() && base.content == content.text && base.subjectId == subjectId && base.isFavorite == isFavorite
            if (!unchanged) {
                dao.update(base.copy(title = title.trim(), content = content.text, subjectId = subjectId, isFavorite = isFavorite, updatedAt = now))
            }
        }
    }

    suspend fun delete() {
        original?.let { dao.delete(it) }
    }
}
