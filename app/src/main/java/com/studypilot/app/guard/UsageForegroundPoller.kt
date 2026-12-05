package com.studypilot.app.guard

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.studypilot.app.domain.ForegroundResolver
import com.studypilot.app.domain.UsageEvent

class UsageForegroundPoller(context: Context) {
    private val manager = context.applicationContext.getSystemService(UsageStatsManager::class.java)
    private val resolver = ForegroundResolver()
    private var lastTime = 0L

    fun poll(): String? {
        val usm = manager ?: return null
        val now = System.currentTimeMillis()
        val from = if (lastTime == 0L) now - 3_600_000L else lastTime - 1000L
        val events = usm.queryEvents(from, now) ?: return resolver.current
        val event = UsageEvents.Event()
        var sawAny = false
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            sawAny = true
            resolver.feed(UsageEvent(pkg, event.eventType, event.timeStamp))
            if (event.timeStamp > lastTime) lastTime = event.timeStamp
        }
        if (!sawAny && lastTime == 0L) lastTime = now
        return resolver.current
    }
}
