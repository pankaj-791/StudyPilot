package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.FocusSession
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FocusHistoryViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)
    private val dao = db.focusDao()

    val sessions: StateFlow<List<FocusSession>?> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val subjects: StateFlow<List<Subject>> = db.subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    fun clearError() { _error.value = null }

    fun clearAll() {
        viewModelScope.launch {
            try {
                dao.deleteAll()
            } catch (e: Exception) {
                _error.value = "Could not clear the history: ${e.message ?: "unknown error"}"
            }
        }
    }
}
