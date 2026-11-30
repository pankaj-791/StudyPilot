package com.studypilot.app.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.QuizAttempt
import com.studypilot.app.data.QuizQuestion
import com.studypilot.app.data.StudyPilotDatabase
import kotlinx.coroutines.launch

class QuizTakeViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val dao = StudyPilotDatabase.get(app).quizDao()
    private val quizId: Long = handle.get<Long>("quizId") ?: -1L
    private var saving = false

    var questions by mutableStateOf<List<QuizQuestion>?>(null)
        private set
    var index by mutableIntStateOf(0)
        private set
    var score by mutableIntStateOf(0)
        private set
    var checked by mutableStateOf(false)
        private set
    var selected by mutableStateOf<Int?>(null)
    var error by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch {
            try {
                questions = dao.getQuestions(quizId).shuffled()
            } catch (e: Exception) {
                error = "Could not load the questions: ${e.message ?: "unknown error"}"
                questions = emptyList()
            }
        }
    }

    fun select(option: Int) {
        if (!checked) selected = option
    }

    fun check() {
        val question = questions?.getOrNull(index) ?: return
        val choice = selected ?: return
        if (checked) return
        checked = true
        if (choice == question.correctIndex) score++
    }

    fun next() {
        val list = questions ?: return
        if (!checked || saving) return
        if (index + 1 >= list.size) {
            saving = true
            viewModelScope.launch {
                try {
                    dao.insertAttempt(QuizAttempt(quizId = quizId, score = score, total = list.size, takenAt = System.currentTimeMillis()))
                    index++
                } catch (e: Exception) {
                    error = "Could not save your score: ${e.message ?: "unknown error"}"
                } finally {
                    saving = false
                }
            }
        } else {
            index++
            selected = null
            checked = false
        }
    }
}
