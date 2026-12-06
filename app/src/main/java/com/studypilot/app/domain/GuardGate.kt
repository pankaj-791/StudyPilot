package com.studypilot.app.domain

object GuardGate {
    fun focusGuardActive(enabled: Boolean, running: Boolean, isFocusPhase: Boolean): Boolean =
        enabled && running && isFocusPhase
}
