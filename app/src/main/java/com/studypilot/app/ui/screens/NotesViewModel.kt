package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Note
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)
    private val allNotes = db.noteDao().observeAll()

    val subjects: StateFlow<List<Subject>> = db.subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val hasAnyNotes: StateFlow<Boolean> = allNotes.map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query
    private val _subjectFilter = MutableStateFlow<Long?>(null)
    val subjectFilter: StateFlow<Long?> = _subjectFilter
    private val _favoritesOnly = MutableStateFlow(false)
    val favoritesOnly: StateFlow<Boolean> = _favoritesOnly

    val notes: StateFlow<List<Note>?> = combine(allNotes, _query, _subjectFilter, _favoritesOnly) { list, q, subject, favorites ->
        list.filter { n ->
            (!favorites || n.isFavorite) &&
                (subject == null || n.subjectId == subject) &&
                (q.isBlank() || n.title.contains(q.trim(), ignoreCase = true) || n.content.contains(q.trim(), ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    fun clearError() { _error.value = null }

    fun setQuery(value: String) { _query.value = value }
    fun setSubjectFilter(id: Long?) { _subjectFilter.value = id }
    fun setFavoritesOnly(value: Boolean) { _favoritesOnly.value = value }
    fun clearFilters() {
        _subjectFilter.value = null
        _favoritesOnly.value = false
    }

    fun toggleFavorite(note: Note) {
        viewModelScope.launch {
            try {
                db.noteDao().update(note.copy(isFavorite = !note.isFavorite))
            } catch (e: Exception) {
                _error.value = "Could not update the note: ${e.message ?: "unknown error"}"
            }
        }
    }
}
