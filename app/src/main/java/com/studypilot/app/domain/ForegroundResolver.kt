package com.studypilot.app.domain

data class UsageEvent(val packageName: String, val type: Int, val time: Long)

class ForegroundResolver {
    var current: String? = null
        private set

    fun feed(event: UsageEvent) {
        when (event.type) {
            RESUMED -> current = event.packageName
            PAUSED -> if (current == event.packageName) current = null
        }
    }

    companion object {
        const val RESUMED = 1
        const val PAUSED = 2
    }
}
