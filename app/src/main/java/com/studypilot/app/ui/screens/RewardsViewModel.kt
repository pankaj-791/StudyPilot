package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.domain.BlockEvent
import com.studypilot.app.domain.DashboardCalculator
import com.studypilot.app.domain.FocusWindow
import com.studypilot.app.domain.RewardLogic
import com.studypilot.app.domain.RewardStats
import com.studypilot.app.domain.RewardsState
import com.studypilot.app.guard.BlockLog
import com.studypilot.app.guard.GuardLists
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class RewardsViewModel(private val app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)

    private val examsAndFocus = combine(db.examDao().observeAll(), db.focusDao().observeAll()) { exams, focus ->
        exams to focus
    }

    private val dashboard = combine(
        db.sessionDao().observeAll(),
        db.subjectDao().observeAll(),
        db.chapterDao().observeAll(),
        db.topicDao().observeAll(),
        examsAndFocus
    ) { sessions, subjects, chapters, topics, examsFocus ->
        DashboardCalculator.calculate(
            sessions, subjects, chapters, topics, examsFocus.first,
            LocalDate.now().toEpochDay(), examsFocus.second
        ) to examsFocus.second
    }

    private val blocks = MutableStateFlow<List<BlockEvent>>(emptyList())

    val state: StateFlow<RewardsState?> = combine(dashboard, blocks) { pair, blockList ->
        val d = pair.first
        val focus = pair.second
        val windows = focus.map { FocusWindow(it.startedAt, it.startedAt + it.actualSeconds * 1000L, it.completed) }
        val stats = RewardStats(
            focusMinutes = d.focusTotalMinutes,
            focusSessionsCompleted = focus.count { it.completed },
            cleanSessions = RewardLogic.cleanSessions(windows, blockList),
            plannerSessionsDone = d.doneCount,
            streakDays = d.streakDays,
            blockedAppsMarked = GuardLists.read(app).block.size
        )
        RewardLogic.build(stats)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            blocks.value = withContext(Dispatchers.IO) { BlockLog.readAll(app) }
        }
    }
}
