package com.studypilot.app.guard

import android.content.Context
import com.studypilot.app.domain.GuardMode

object GuardSettings {
    private const val PREFS = "studypilot_prefs"
    private const val KEY_MODE = "guard_mode"

    fun readMode(context: Context): GuardMode =
        GuardMode.fromName(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_MODE, null))

    fun saveMode(context: Context, mode: GuardMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_MODE, mode.name).apply()
    }
}
