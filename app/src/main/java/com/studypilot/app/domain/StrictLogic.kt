package com.studypilot.app.domain

object StrictLogic {
    const val COOLDOWN_SECONDS = 60
    const val UNLOCK_MINUTES = 15
    const val PHRASE = "UNLOCK"

    val EXTRA_BLOCKED = setOf(
        "com.android.settings",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller"
    )

    fun isLocked(strictOn: Boolean, guardRunning: Boolean, emergencyUnlocked: Boolean): Boolean =
        strictOn && guardRunning && !emergencyUnlocked

    fun extraBlocked(packageName: String): Boolean = packageName in EXTRA_BLOCKED

    fun phraseMatches(input: String): Boolean = input.trim().equals(PHRASE, ignoreCase = true)

    fun cooldownLeftSeconds(nowMs: Long, untilMs: Long): Int =
        if (untilMs <= nowMs) 0 else ((untilMs - nowMs + 999) / 1000).toInt()

    fun canConfirm(input: String, nowMs: Long, cooldownUntilMs: Long): Boolean =
        cooldownUntilMs > 0 && nowMs >= cooldownUntilMs && phraseMatches(input)
}
