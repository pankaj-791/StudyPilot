package com.studypilot.app.guard

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object GuardSession {
    @Volatile
    var focusActive = false

    private val _testUntil = MutableStateFlow(0L)
    val testUntil: StateFlow<Long> = _testUntil.asStateFlow()

    private val _blockedCount = MutableStateFlow(0)
    val blockedCount: StateFlow<Int> = _blockedCount.asStateFlow()

    private val _lastBlocked = MutableStateFlow<String?>(null)
    val lastBlocked: StateFlow<String?> = _lastBlocked.asStateFlow()

    fun startTest(seconds: Int) {
        _blockedCount.value = 0
        _lastBlocked.value = null
        _testUntil.value = SystemClock.elapsedRealtime() + seconds * 1000L
    }

    fun stopTest() {
        _testUntil.value = 0L
    }

    fun isActive(): Boolean = focusActive || SystemClock.elapsedRealtime() < _testUntil.value

    fun recordBlock(packageName: String) {
        _blockedCount.value = _blockedCount.value + 1
        _lastBlocked.value = packageName
    }
}
