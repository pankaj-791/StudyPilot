package com.studypilot.app.guard

import android.content.Context
import android.content.Intent
import com.studypilot.app.domain.AppEntry
import com.studypilot.app.domain.MarkSets

object GuardLists {
    private const val PREFS = "studypilot_prefs"
    private const val KEY_BLOCK = "guard_block"
    private const val KEY_ALLOW = "guard_allow"

    fun read(context: Context): MarkSets {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return MarkSets(
            p.getStringSet(KEY_BLOCK, emptySet())?.toSet() ?: emptySet(),
            p.getStringSet(KEY_ALLOW, emptySet())?.toSet() ?: emptySet()
        )
    }

    fun save(context: Context, marks: MarkSets) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putStringSet(KEY_BLOCK, HashSet(marks.block))
            .putStringSet(KEY_ALLOW, HashSet(marks.allow))
            .apply()
    }
}

object AppLister {
    fun launchable(context: Context): List<AppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { AppEntry(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}
