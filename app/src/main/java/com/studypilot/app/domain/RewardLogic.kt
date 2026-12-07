package com.studypilot.app.domain

import kotlin.math.sqrt

data class RewardStats(
    val focusMinutes: Int,
    val focusSessionsCompleted: Int,
    val cleanSessions: Int,
    val plannerSessionsDone: Int,
    val streakDays: Int,
    val blockedAppsMarked: Int
)

data class FocusWindow(val startMs: Long, val endMs: Long, val completed: Boolean)

data class LevelInfo(val level: Int, val xpIntoLevel: Int, val xpForNext: Int) {
    val fraction: Float
        get() = if (xpForNext <= 0) 0f else (xpIntoLevel.toFloat() / xpForNext).coerceIn(0f, 1f)
}

data class AchievementState(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int
) {
    val unlocked: Boolean
        get() = current >= target
    val shownCurrent: Int
        get() = minOf(current, target)
    val fraction: Float
        get() = if (target <= 0) 1f else (shownCurrent.toFloat() / target).coerceIn(0f, 1f)
}

data class RewardsState(
    val stats: RewardStats,
    val xp: Int,
    val level: LevelInfo,
    val achievements: List<AchievementState>
) {
    val unlockedCount: Int
        get() = achievements.count { it.unlocked }
}

object RewardLogic {
    fun xp(s: RewardStats): Int =
        s.focusMinutes + 10 * s.focusSessionsCompleted + 15 * s.cleanSessions + 10 * s.plannerSessionsDone

    fun level(xp: Int): LevelInfo {
        val safe = xp.coerceAtLeast(0)
        val level = 1 + sqrt(safe / 100.0).toInt()
        val base = (level - 1) * (level - 1) * 100
        val needed = (2 * level - 1) * 100
        return LevelInfo(level, safe - base, needed)
    }

    fun cleanSessions(windows: List<FocusWindow>, blocks: List<BlockEvent>): Int =
        windows.count { w -> w.completed && blocks.none { it.timeMs in w.startMs..w.endMs } }

    fun achievements(s: RewardStats): List<AchievementState> = listOf(
        AchievementState("first_focus", "First step", "Complete a focus session", s.focusSessionsCompleted, 1),
        AchievementState("sessions_10", "Getting going", "Complete 10 focus sessions", s.focusSessionsCompleted, 10),
        AchievementState("sessions_50", "Habit builder", "Complete 50 focus sessions", s.focusSessionsCompleted, 50),
        AchievementState("hours_10", "Ten hours deep", "Focus for 10 hours in total", s.focusMinutes, 600),
        AchievementState("hours_50", "Fifty hours deep", "Focus for 50 hours in total", s.focusMinutes, 3000),
        AchievementState("streak_3", "Three in a row", "Keep a 3 day study streak", s.streakDays, 3),
        AchievementState("streak_7", "One week strong", "Keep a 7 day study streak", s.streakDays, 7),
        AchievementState("streak_30", "Thirty days", "Keep a 30 day study streak", s.streakDays, 30),
        AchievementState("clean_1", "Clean run", "Finish a focus session without Focus Guard stopping an app", s.cleanSessions, 1),
        AchievementState("clean_10", "Iron focus", "Finish 10 focus sessions without Focus Guard stopping an app", s.cleanSessions, 10),
        AchievementState("guard_rails", "Guard rails", "Mark 3 apps as Block in Focus Guard", s.blockedAppsMarked, 3),
        AchievementState("planner_10", "Plan follower", "Finish 10 planned study sessions", s.plannerSessionsDone, 10)
    )

    fun build(s: RewardStats): RewardsState {
        val xp = xp(s)
        return RewardsState(s, xp, level(xp), achievements(s))
    }
}
