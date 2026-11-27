package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Flashcard
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class FlashcardsViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)
    private val dao = db.flashcardDao()

    val subjects: StateFlow<List<Subject>> = db.subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filter = MutableStateFlow<Long?>(null)
    val filter: StateFlow<Long?> = _filter

    val cards: StateFlow<List<Flashcard>?> = combine(dao.observeAll(), _filter) { list, f ->
        if (f == null) list else list.filter { it.subjectId == f }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    fun clearError() { _error.value = null }

    fun setFilter(id: Long?) { _filter.value = id }

    fun save(existing: Flashcard?, subjectId: Long?, front: String, back: String) {
        viewModelScope.launch {
            try {
                if (existing == null) {
                    dao.insert(
                        Flashcard(
                            subjectId = subjectId,
                            front = front.trim(),
                            back = back.trim(),
                            dueEpochDay = LocalDate.now().toEpochDay(),
                            createdAt = System.currentTimeMillis()
                        )
                    )
                } else {
                    dao.update(existing.copy(subjectId = subjectId, front = front.trim(), back = back.trim()))
                }
            } catch (e: Exception) {
                _error.value = "Could not save the flashcard: ${e.message ?: "unknown error"}"
            }
        }
    }

    fun delete(card: Flashcard) {
        viewModelScope.launch {
            try {
                dao.delete(card)
            } catch (e: Exception) {
                _error.value = "Could not delete the flashcard: ${e.message ?: "unknown error"}"
            }
        }
    }
}
