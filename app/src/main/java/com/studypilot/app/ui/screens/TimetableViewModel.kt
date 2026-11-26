package com.studypilot.app.ui.screens

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.studypilot.app.data.SessionStatus
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.StudySession
import com.studypilot.app.data.Subject
import com.studypilot.app.data.Topic
import com.studypilot.app.domain.PlanTopic
import com.studypilot.app.domain.TimetableGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TimetableViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)
    private val prefs = app.getSharedPreferences("studypilot_prefs", Context.MODE_PRIVATE)

    val savedDailyMinutes: Int get() = prefs.getInt("daily_minutes", 180)

    val subjects: StateFlow<List<Subject>> = db.subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val topics: StateFlow<List<Topic>> = db.topicDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val sessions: StateFlow<List<StudySession>?> = db.sessionDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _draft = MutableStateFlow<List<StudySession>?>(null)
    val draft: StateFlow<List<StudySession>?> = _draft
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    fun clearError() { _error.value = null }

    private fun launchSafely(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: Exception) {
                _error.value = "Something went wrong: ${e.message ?: "unknown error"}"
            }
        }
    }

    fun generate(days: Int, dailyMinutes: Int) {
        prefs.edit().putInt("daily_minutes", dailyMinutes).apply()
        launchSafely {
            val allSubjects = db.subjectDao().observeAll().first()
            val allChapters = db.chapterDao().observeAll().first()
            val allTopics = db.topicDao().observeAll().first()
            val allExams = db.examDao().observeAll().first()
            val chapterSubject = allChapters.associate { it.id to it.subjectId }
            val chapterOrder = allChapters.withIndex().associate { it.value.id to it.index }
            val planTopics = allTopics
                .sortedWith(compareBy<Topic>({ chapterOrder[it.chapterId] ?: 0 }, { it.createdAt }))
                .mapNotNull { t -> chapterSubject[t.chapterId]?.let { PlanTopic(t.id, it, t.isCompleted) } }
            val plan = TimetableGenerator.generate(
                allSubjects, planTopics, allExams, LocalDate.now().toEpochDay(), days, dailyMinutes
            )
            if (plan.isEmpty()) {
                _error.value = "Could not create a plan. Add at least one subject first."
            } else {
                _draft.value = plan
            }
        }
    }

    fun acceptDraft() {
        val plan = _draft.value ?: return
        val today = LocalDate.now().toEpochDay()
        launchSafely {
            db.withTransaction {
                db.sessionDao().deletePlannedFrom(today)
                db.sessionDao().insertAll(plan)
            }
            _draft.value = null
        }
    }

    fun discardDraft() { _draft.value = null }

    fun toggleDone(session: StudySession) = launchSafely {
        val newStatus = if (session.status == SessionStatus.DONE) SessionStatus.PLANNED else SessionStatus.DONE
        db.sessionDao().update(session.copy(status = newStatus))
    }

    fun delete(session: StudySession) = launchSafely { db.sessionDao().delete(session) }

    fun saveSession(existing: StudySession?, subjectId: Long, dateEpochDay: Long, minutes: Int) = launchSafely {
        if (existing == null) {
            db.sessionDao().insert(StudySession(subjectId = subjectId, dateEpochDay = dateEpochDay, durationMinutes = minutes))
        } else {
            db.sessionDao().update(existing.copy(subjectId = subjectId, dateEpochDay = dateEpochDay, durationMinutes = minutes, topicId = if (existing.subjectId == subjectId) existing.topicId else null))
        }
    }
}
