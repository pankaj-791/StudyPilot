package com.studypilot.app.domain

data class AppEntry(val packageName: String, val label: String)

enum class AppMark { NONE, BLOCK, ALLOW }

data class MarkSets(val block: Set<String>, val allow: Set<String>) {
    fun markOf(packageName: String): AppMark = when (packageName) {
        in block -> AppMark.BLOCK
        in allow -> AppMark.ALLOW
        else -> AppMark.NONE
    }
}

object AppPickerLogic {
    val SUGGESTED_DISTRACTIONS = listOf(
        "com.google.android.youtube",
        "com.instagram.android",
        "com.facebook.katana",
        "com.snapchat.android",
        "com.zhiliaoapp.musically",
        "com.twitter.android",
        "com.reddit.frontpage",
        "com.netflix.mediaclient",
        "com.discord",
        "in.mohalla.sharechat",
        "com.pinterest"
    )

    fun filter(apps: List<AppEntry>, query: String): List<AppEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return apps
        return apps.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
    }

    fun filterByMark(apps: List<AppEntry>, marks: MarkSets, mark: AppMark?): List<AppEntry> =
        if (mark == null) apps else apps.filter { marks.markOf(it.packageName) == mark }

    fun sortedAlphabetically(apps: List<AppEntry>): List<AppEntry> =
        apps.sortedWith(compareBy<AppEntry> { it.label.lowercase() }.thenBy { it.packageName })

    fun setMark(marks: MarkSets, packageName: String, mark: AppMark): MarkSets {
        val block = marks.block - packageName
        val allow = marks.allow - packageName
        return when (mark) {
            AppMark.BLOCK -> MarkSets(block + packageName, allow)
            AppMark.ALLOW -> MarkSets(block, allow + packageName)
            AppMark.NONE -> MarkSets(block, allow)
        }
    }

    fun addSuggested(marks: MarkSets, installed: List<AppEntry>): MarkSets {
        val names = installed.map { it.packageName }.toSet()
        val toAdd = SUGGESTED_DISTRACTIONS.filter { it in names && marks.markOf(it) == AppMark.NONE }
        return MarkSets(marks.block + toAdd, marks.allow)
    }
}
