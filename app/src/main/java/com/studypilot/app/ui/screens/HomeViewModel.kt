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

    val dashboard: StateFlow<DashboardData?> = combine(
        db.sessionDao().observeAll(),
        db.subjectDao().observeAll(),
        db.chapterDao().observeAll(),
        db.topicDao().observeAll(),
        db.examDao().observeAll()
    ) { sessions, subjects, chapters, topics, exams ->
        DashboardCalculator.calculate(sessions, subjects, chapters, topics, exams, LocalDate.now().toEpochDay())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
