package com.studypilot.app.guard

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.studypilot.app.domain.BlockDebounce
import com.studypilot.app.domain.BlockDecision
import com.studypilot.app.domain.StrictLogic

class FocusGuardAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val debounce = BlockDebounce()

    override fun onServiceConnected() {
        super.onServiceConnected()
        StrictMode.init(this)
        ForegroundTracker.setConnected(true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        ForegroundTracker.report(pkg)
        if (!guardActive()) return
        val strictExtra = StrictMode.isLocked() && StrictLogic.extraBlocked(pkg)
        val block = strictExtra || BlockDecision.shouldBlock(
            pkg, GuardSettings.readMode(this), GuardLists.read(this), Exemptions.get(this)
        )
        if (!block) return
        if (!debounce.allow(pkg, SystemClock.elapsedRealtime())) return
        GuardSession.recordBlock(pkg)
        if (!GuardSession.isActive()) BlockLog.append(this, pkg)
        performGlobalAction(GLOBAL_ACTION_HOME)
        handler.postDelayed({ BlockActivity.launch(this, pkg) }, 350)
    }

    private fun guardActive(): Boolean {
        if (GuardSession.isActive()) return true
        if (StrictMode.isUnlockedNow()) return false
        return StrictMode.focusGuardOn()
    }

    override fun onInterrupt() {
    }

    override fun onUnbind(intent: Intent?): Boolean {
        handler.removeCallbacksAndMessages(null)
        ForegroundTracker.setConnected(false)
        return super.onUnbind(intent)
    }
}
