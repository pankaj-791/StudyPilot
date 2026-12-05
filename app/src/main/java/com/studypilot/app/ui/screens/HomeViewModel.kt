package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.domain.DashboardCalculator
import com.studypilot.app.domain.DashboardData
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)

    private val examsAndFocus = combine(db.examDao().observeAll(), db.focusDao().observeAll()) { exams, focus ->
        exams to focus
    }

    val dashboard: StateFlow<DashboardData?> = combine(
        db.sessionDao().observeAll(),
        db.subjectDao().observeAll(),
        db.chapterDao().observeAll(),
        db.topicDao().observeAll(),
        examsAndFocus
    ) { sessions, subjects, chapters, topics, examsFocus ->
        DashboardCalculator.calculate(
            sessions, subjects, chapters, topics, examsFocus.first,
            LocalDate.now().toEpochDay(), examsFocus.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
