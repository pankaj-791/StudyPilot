package com.studypilot.app.guard

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.view.inputmethod.InputMethodManager
import com.studypilot.app.domain.BlockDecision

object Exemptions {
    private var cached: Set<String> = emptySet()
    private var cachedAt = 0L

    fun get(context: Context): Set<String> {
        val now = SystemClock.elapsedRealtime()
        if (cachedAt == 0L || now - cachedAt > 60_000L) {
            cached = build(context.applicationContext)
            cachedAt = now
        }
        return cached
    }

    private fun build(context: Context): Set<String> {
        val result = HashSet<String>(BlockDecision.ALWAYS_EXEMPT)
        result.add(context.packageName)
        try {
            val pm = context.packageManager
            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            pm.queryIntentActivities(home, 0).forEach { result.add(it.activityInfo.packageName) }
        } catch (e: Exception) {
            // Without the launcher list the always-exempt system apps still apply.
        }
        try {
            context.getSystemService(InputMethodManager::class.java)
                ?.enabledInputMethodList
                ?.forEach { result.add(it.packageName) }
        } catch (e: Exception) {
            // Keyboards simply stay unlisted; the system UI exemption still covers most cases.
        }
        return result
    }
}
