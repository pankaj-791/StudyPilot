package com.studypilot.app.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Flashcard
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.domain.Leitner
import kotlinx.coroutines.launch
import java.time.LocalDate

class FlashcardReviewViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val dao = StudyPilotDatabase.get(app).flashcardDao()
    private val subjectId: Long = handle.get<Long>("subjectId") ?: -1L
    private var saving = false

    var cards by mutableStateOf<List<Flashcard>?>(null)
        private set
    var index by mutableIntStateOf(0)
        private set
    var knew by mutableIntStateOf(0)
        private set
    var revealed by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch {
            try {
                val today = LocalDate.now().toEpochDay()
                cards = dao.getAll()
                    .filter { Leitner.isDue(it.dueEpochDay, today) && (subjectId == -1L || it.subjectId == subjectId) }
                    .shuffled()
            } catch (e: Exception) {
                error = "Could not load the flashcards: ${e.message ?: "unknown error"}"
                cards = emptyList()
            }
        }
    }

    fun answer(knewIt: Boolean) {
        val card = cards?.getOrNull(index) ?: return
        if (saving) return
        saving = true
        viewModelScope.launch {
            try {
                val result = Leitner.next(card.box, knewIt, LocalDate.now().toEpochDay())
                dao.update(card.copy(box = result.box, dueEpochDay = result.dueEpochDay, reviewCount = card.reviewCount + 1))
                if (knewIt) knew++
                index++
                revealed = false
            } catch (e: Exception) {
                error = "Could not save your answer: ${e.message ?: "unknown error"}"
            } finally {
                saving = false
            }
        }
    }
}
