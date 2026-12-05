package com.studypilot.app.domain

import com.studypilot.app.data.Chapter
import com.studypilot.app.data.Exam
import com.studypilot.app.data.FocusSession
import com.studypilot.app.data.SessionStatus
import com.studypilot.app.data.StudySession
import com.studypilot.app.data.Subject
import com.studypilot.app.data.Topic
import java.time.Instant
import java.time.ZoneId

data class SubjectProgress(val subject: Subject, val completedTopics: Int, val totalTopics: Int)

data class DashboardData(
    val todayPlannedMinutes: Int,
    val todayDoneMinutes: Int,
    val totalDoneMinutes: Int,
    val doneCount: Int,
    val pendingCount: Int,
    val missedCount: Int,
    val streakDays: Int,
    val nextSession: StudySession?,
    val nextSessionSubject: Subject?,
    val nextSessionTopic: String?,
    val nextExam: Exam?,
    val nextExamSubject: Subject?,
    val subjectProgress: List<SubjectProgress>,
    val hasSubjects: Boolean,
    val focusTodayMinutes: Int = 0,
    val focusTotalMinutes: Int = 0
)

object DashboardCalculator {
    const val MIN_STREAK_FOCUS_SECONDS = 600

    fun calculate(
        sessions: List<StudySession>,
        subjects: List<Subject>,
        chapters: List<Chapter>,
        topics: List<Topic>,
        exams: List<Exam>,
        today: Long,
        focusSessions: List<FocusSession> = emptyList(),
        zone: ZoneId = ZoneId.systemDefault()
    ): DashboardData {
        val done = sessions.filter { it.status == SessionStatus.DONE }
        val planned = sessions.filter { it.status != SessionStatus.DONE }
        val todaySessions = sessions.filter { it.dateEpochDay == today }
        val upcoming = planned.filter { it.dateEpochDay >= today }.sortedWith(compareBy<StudySession>({ it.dateEpochDay }, { it.id }))
        val next = upcoming.firstOrNull()
        fun dayOf(s: FocusSession): Long = Instant.ofEpochMilli(s.startedAt).atZone(zone).toLocalDate().toEpochDay()
        val focusDays = focusSessions.filter { it.actualSeconds >= MIN_STREAK_FOCUS_SECONDS }.map { dayOf(it) }
        val studyDays = done.map { it.dateEpochDay }.toSet() + focusDays
        var day = if (today in studyDays) today else today - 1
        var streak = 0
        while (day in studyDays) {
            streak++
            day--
        }
        val nextExam = exams.filter { it.dateEpochDay >= today }.minByOrNull { it.dateEpochDay }
        val chapterSubject = chapters.associate { it.id to it.subjectId }
        val progress = subjects.map { s ->
            val own = topics.filter { chapterSubject[it.chapterId] == s.id }
            SubjectProgress(s, own.count { it.isCompleted }, own.size)
        }
        return DashboardData(
            todayPlannedMinutes = todaySessions.sumOf { it.durationMinutes },
            todayDoneMinutes = todaySessions.filter { it.status == SessionStatus.DONE }.sumOf { it.durationMinutes },
            totalDoneMinutes = done.sumOf { it.durationMinutes },
            doneCount = done.size,
            pendingCount = upcoming.size,
            missedCount = planned.count { it.dateEpochDay < today },
            streakDays = streak,
            nextSession = next,
            nextSessionSubject = subjects.firstOrNull { it.id == next?.subjectId },
            nextSessionTopic = topics.firstOrNull { it.id == next?.topicId }?.name,
            nextExam = nextExam,
            nextExamSubject = subjects.firstOrNull { it.id == nextExam?.subjectId },
            subjectProgress = progress,
            hasSubjects = subjects.isNotEmpty(),
            focusTodayMinutes = focusSessions.filter { dayOf(it) == today }.sumOf { it.actualSeconds } / 60,
            focusTotalMinutes = focusSessions.sumOf { it.actualSeconds } / 60
        )
    }
}
