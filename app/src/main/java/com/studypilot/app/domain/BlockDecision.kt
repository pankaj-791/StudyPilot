package com.studypilot.app.domain

enum class GuardMode {
    BLOCK_LIST,
    ALLOW_LIST;

    companion object {
        fun fromName(name: String?): GuardMode = entries.firstOrNull { it.name == name } ?: BLOCK_LIST
    }
}

object BlockDecision {
    val ALWAYS_EXEMPT = setOf(
        "android",
        "com.android.systemui",
        "com.android.settings",
        "com.android.phone",
        "com.android.server.telecom",
        "com.android.incallui",
        "com.android.dialer",
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        "com.android.emergency",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller"
    )

    fun shouldBlock(packageName: String?, mode: GuardMode, marks: MarkSets, exempt: Set<String>): Boolean {
        if (packageName.isNullOrEmpty()) return false
        if (packageName in exempt || packageName in ALWAYS_EXEMPT) return false
        return when (mode) {
            GuardMode.BLOCK_LIST -> packageName in marks.block
            GuardMode.ALLOW_LIST -> packageName !in marks.allow
        }
    }
}

class BlockDebounce(private val windowMs: Long = 1500L) {
    private var lastPackage: String? = null
    private var lastAt = Long.MIN_VALUE / 2

    fun allow(packageName: String, nowMs: Long): Boolean {
        if (packageName == lastPackage && nowMs - lastAt < windowMs) return false
        lastPackage = packageName
        lastAt = nowMs
        return true
    }
}
