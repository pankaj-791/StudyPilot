package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Quiz
import com.studypilot.app.data.QuizAttempt
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QuizRow(val quiz: Quiz, val questionCount: Int, val lastAttempt: QuizAttempt?)

class QuizzesViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)
    private val dao = db.quizDao()

    val subjects: StateFlow<List<Subject>> = db.subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rows: StateFlow<List<QuizRow>?> = combine(dao.observeAll(), dao.observeQuestionCounts(), dao.observeAllAttempts()) { quizzes, counts, attempts ->
        val countMap = counts.associate { it.quizId to it.questionCount }
        val lastMap = attempts.groupBy { it.quizId }.mapValues { it.value.first() }
        quizzes.map { QuizRow(it, countMap[it.id] ?: 0, lastMap[it.id]) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    fun clearError() { _error.value = null }

    fun create(title: String, subjectId: Long?) {
        viewModelScope.launch {
            try {
                dao.insert(Quiz(subjectId = subjectId, title = title.trim(), createdAt = System.currentTimeMillis()))
            } catch (e: Exception) {
                _error.value = "Could not create the quiz: ${e.message ?: "unknown error"}"
            }
        }
    }

    fun delete(quiz: Quiz) {
        viewModelScope.launch {
            try {
                dao.delete(quiz)
            } catch (e: Exception) {
                _error.value = "Could not delete the quiz: ${e.message ?: "unknown error"}"
            }
        }
    }
}
