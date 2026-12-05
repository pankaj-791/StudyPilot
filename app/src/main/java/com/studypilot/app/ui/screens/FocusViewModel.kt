package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import com.studypilot.app.focus.FocusEngine
import com.studypilot.app.focus.FocusState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FocusViewModel(app: Application) : AndroidViewModel(app) {
    init {
        FocusEngine.attach(app)
    }

    val state: StateFlow<FocusState> = FocusEngine.state

    val subjects: StateFlow<List<Subject>> = StudyPilotDatabase.get(app).subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
