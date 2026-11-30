package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Quiz
import com.studypilot.app.data.QuizAttempt
import com.studypilot.app.data.QuizQuestion
import com.studypilot.app.data.StudyPilotDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QuizDetailViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val dao = StudyPilotDatabase.get(app).quizDao()
    private val quizId: Long = handle.get<Long>("quizId") ?: -1L

    val quiz: StateFlow<Quiz?> = dao.observeById(quizId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val questions: StateFlow<List<QuizQuestion>> = dao.observeQuestions(quizId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val attempts: StateFlow<List<QuizAttempt>> = dao.observeAttempts(quizId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    fun clearError() { _error.value = null }

    fun saveQuestion(existing: QuizQuestion?, text: String, options: List<String>, correctIndex: Int, explanation: String) {
        viewModelScope.launch {
            try {
                val o = options.map { it.trim() }
                if (existing == null) {
                    dao.insertQuestion(
                        QuizQuestion(
                            quizId = quizId, text = text.trim(),
                            optionA = o[0], optionB = o[1], optionC = o[2], optionD = o[3],
                            correctIndex = correctIndex, explanation = explanation.trim(),
                            createdAt = System.currentTimeMillis()
                        )
                    )
                } else {
                    dao.updateQuestion(
                        existing.copy(
                            text = text.trim(),
                            optionA = o[0], optionB = o[1], optionC = o[2], optionD = o[3],
                            correctIndex = correctIndex, explanation = explanation.trim()
                        )
                    )
                }
            } catch (e: Exception) {
                _error.value = "Could not save the question: ${e.message ?: "unknown error"}"
            }
        }
    }

    fun deleteQuestion(question: QuizQuestion) {
        viewModelScope.launch {
            try {
                dao.deleteQuestion(question)
            } catch (e: Exception) {
                _error.value = "Could not delete the question: ${e.message ?: "unknown error"}"
            }
        }
    }
}
