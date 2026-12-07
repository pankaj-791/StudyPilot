package com.studypilot.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Single source of truth for every colour in the app.
// Screens must read colours from MaterialTheme.colorScheme or MaterialTheme.studyColors.
// Never write Color(0x...) inside a screen.

// ---- Light palette (60 / 30 / 10) ----
internal val LightBackground = Color(0xFFF5F3EF)      // 60%
internal val LightCard = Color(0xFFE5E1D8)            // 30%
internal val LightAccent = Color(0xFF718575)          // 10%
internal val LightTextPrimary = Color(0xFF252722)
internal val LightTextSecondary = Color(0xFF77766F)
internal val LightBorder = Color(0xFFD5D1C8)
internal val LightWhite = Color(0xFFFFFFFF)
internal val LightWarning = Color(0xFFC49A58)
internal val LightError = Color(0xFFB96B62)

// ---- Dark palette (60 / 30 / 10) ----
internal val DarkBackground = Color(0xFF101416)       // 60%
internal val DarkCard = Color(0xFF202729)             // 30%
internal val DarkAccent = Color(0xFF78A990)           // 10%
internal val DarkTextPrimary = Color(0xFFF1F0EA)
internal val DarkTextSecondary = Color(0xFFA5ADA8)
internal val DarkBorder = Color(0xFF343D3E)
internal val DarkElevated = Color(0xFF293233)
internal val DarkWarning = Color(0xFFC49A58)
internal val DarkError = Color(0xFFC77C72)

// Gold is reserved for achievements, levels and favourite stars.
val Gold = Color(0xFFC9A24B)

/** Colours that Material's ColorScheme has no slot for. Read with MaterialTheme.studyColors. */
@Immutable
class StudyPilotColors(
    val success: Color,
    val warning: Color,
    val gold: Color,
    val border: Color,
    val elevated: Color,
    val textSecondary: Color,
    val isDark: Boolean
)

internal val LightStudyColors = StudyPilotColors(
    success = LightAccent,
    warning = LightWarning,
    gold = Gold,
    border = LightBorder,
    elevated = LightWhite,
    textSecondary = LightTextSecondary,
    isDark = false
)

internal val DarkStudyColors = StudyPilotColors(
    success = DarkAccent,
    warning = DarkWarning,
    gold = Gold,
    border = DarkBorder,
    elevated = DarkElevated,
    textSecondary = DarkTextSecondary,
    isDark = true
)
