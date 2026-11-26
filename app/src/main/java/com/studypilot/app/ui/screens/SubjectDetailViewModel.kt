package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Chapter
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import com.studypilot.app.data.Topic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SubjectDetailViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)
    private val subjectId: Long = handle.get<Long>("subjectId") ?: -1L

    val subject: StateFlow<Subject?> = db.subjectDao().observeById(subjectId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val chapters: StateFlow<List<Chapter>?> = db.chapterDao().observeForSubject(subjectId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val topics: StateFlow<List<Topic>> = db.topicDao().observeForSubject(subjectId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

    fun addChapter(name: String) = launchSafely { db.chapterDao().insert(Chapter(subjectId = subjectId, name = name)) }
    fun updateChapter(chapter: Chapter) = launchSafely { db.chapterDao().update(chapter) }
    fun deleteChapter(chapter: Chapter) = launchSafely { db.chapterDao().delete(chapter) }
    fun addTopic(chapterId: Long, name: String) = launchSafely { db.topicDao().insert(Topic(chapterId = chapterId, name = name)) }
    fun updateTopic(topic: Topic) = launchSafely { db.topicDao().update(topic) }
    fun deleteTopic(topic: Topic) = launchSafely { db.topicDao().delete(topic) }
}
