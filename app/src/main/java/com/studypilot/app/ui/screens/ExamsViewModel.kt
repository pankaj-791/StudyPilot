package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Exam
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExamsViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)

    val subjects: StateFlow<List<Subject>> = db.subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val exams: StateFlow<List<Exam>?> = db.examDao().observeAll()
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

    fun add(subjectId: Long, name: String, dateEpochDay: Long) = launchSafely { db.examDao().insert(Exam(subjectId = subjectId, name = name, dateEpochDay = dateEpochDay)) }
    fun update(exam: Exam) = launchSafely { db.examDao().update(exam) }
    fun delete(exam: Exam) = launchSafely { db.examDao().delete(exam) }
}
