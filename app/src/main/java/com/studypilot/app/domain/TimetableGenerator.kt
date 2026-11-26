package com.studypilot.app.domain

import com.studypilot.app.data.Exam
import com.studypilot.app.data.StudySession
import com.studypilot.app.data.Subject

data class PlanTopic(val id: Long, val subjectId: Long, val isCompleted: Boolean)

object TimetableGenerator {
    const val BLOCK_MINUTES = 30
    private const val MAX_BLOCKS_PER_SESSION = 3

    private class Slot(val subject: Subject, val revision: Boolean, var blocks: Int)

    fun generate(
        subjects: List<Subject>,
        topics: List<PlanTopic>,
        exams: List<Exam>,
        today: Long,
        days: Int,
        dailyMinutes: Int
    ): List<StudySession> {
        if (subjects.isEmpty() || days <= 0 || dailyMinutes < BLOCK_MINUTES) return emptyList()
        val blocksPerDay = dailyMinutes / BLOCK_MINUTES
        val subjectsWithTopics = topics.map { it.subjectId }.toSet()
        val subjectsWithPending = topics.filter { !it.isCompleted }.map { it.subjectId }.toSet()
        val revisionSubjects = subjects.filter { s -> topics.any { it.subjectId == s.id && it.isCompleted } }
        val assigned = HashMap<Long, Int>()
        val cursors = HashMap<Pair<Long, Boolean>, Int>()
        val result = mutableListOf<StudySession>()

        fun urgency(subjectId: Long, day: Long): Double {
            val next = exams.filter { it.subjectId == subjectId && it.dateEpochDay >= day }
                .minOfOrNull { it.dateEpochDay - day } ?: return 1.0
            return when {
                next <= 7 -> 3.0
                next <= 14 -> 2.0
                next <= 30 -> 1.5
                else -> 1.0
            }
        }

        fun priority(s: Subject, day: Long, previous: Subject?): Double {
            val difficulty = when (s.difficulty) { 0 -> 1.0; 2 -> 3.0; else -> 2.0 }
            var weight = difficulty * urgency(s.id, day)
            if (s.id in subjectsWithTopics && s.id !in subjectsWithPending) weight *= 0.3
            if (previous != null && previous.id == s.id) weight *= 0.7
            return weight / ((assigned[s.id] ?: 0) + 1)
        }

        fun pickTopic(subjectId: Long, revision: Boolean): Long? {
            val list = topics.filter { it.subjectId == subjectId && it.isCompleted == revision }
            if (list.isEmpty()) return null
            val key = Pair(subjectId, revision)
            val index = cursors[key] ?: 0
            cursors[key] = index + 1
            return list[index % list.size].id
        }

        for (dayIndex in 0 until days) {
            val day = today + dayIndex
            val slots = mutableListOf<Slot>()
            for (block in 0 until blocksPerDay) {
                val isRevision = block == blocksPerDay - 1 && blocksPerDay >= 3 && revisionSubjects.isNotEmpty()
                val pool = if (isRevision) revisionSubjects else subjects
                val previous = slots.lastOrNull()?.subject
                val chosen = pool.maxByOrNull { priority(it, day, previous) } ?: continue
                assigned[chosen.id] = (assigned[chosen.id] ?: 0) + 1
                val last = slots.lastOrNull()
                if (last != null && last.subject.id == chosen.id && last.revision == isRevision && last.blocks < MAX_BLOCKS_PER_SESSION) {
                    last.blocks++
                } else {
                    slots.add(Slot(chosen, isRevision, 1))
                }
            }
            for (slot in slots) {
                result.add(
                    StudySession(
                        subjectId = slot.subject.id,
                        topicId = pickTopic(slot.subject.id, slot.revision),
                        dateEpochDay = day,
                        durationMinutes = slot.blocks * BLOCK_MINUTES,
                        isRevision = slot.revision
                    )
                )
            }
        }
        return result
    }
}
