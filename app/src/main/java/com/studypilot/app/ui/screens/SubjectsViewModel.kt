package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SubjectsViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = StudyPilotDatabase.get(app).subjectDao()

    val subjects: StateFlow<List<Subject>?> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun clearError() { _error.value = null }

    private fun launchSafely(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: Exception) {
                _error.value = "Could not save changes: ${e.message ?: "unknown error"}"
            }
        }
    }

    fun add(name: String, difficulty: Int, colorArgb: Long) = launchSafely { dao.insert(Subject(name = name, colorArgb = colorArgb, difficulty = difficulty)) }
    fun update(subject: Subject) = launchSafely { dao.update(subject) }
    fun delete(subject: Subject) = launchSafely { dao.delete(subject) }
}
