package com.studypilot.app.ui.theme

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/** Shared spacing and size values, so every screen looks consistent. */
object Dimens {
    val ScreenPadding = 20.dp
    val CardPadding = 16.dp
    val Gap = 12.dp
    val ButtonHeight = 48.dp
    val BorderWidth = 1.dp
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

/** Remembers the chosen theme so it survives restarting the app. */
object ThemePrefs {
    private const val FILE = "studypilot_prefs"
    private const val KEY = "theme_mode"

    fun load(context: Context): ThemeMode =
        ThemeMode.fromKey(context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null))

    fun save(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, mode.key).apply()
    }
}

/** Any screen can read or change the theme through LocalThemeController. */
class ThemeController(val mode: ThemeMode, val setMode: (ThemeMode) -> Unit)

val LocalThemeController = staticCompositionLocalOf { ThemeController(ThemeMode.SYSTEM) { } }

/** Extra colours that Material does not have: MaterialTheme.studyColors.success and so on. */
@Immutable
class StudyPilotColors(
    val success: Color,
    val warning: Color,
    val gold: Color,
    val border: Color,
    val elevated: Color,
    val isDark: Boolean
)

private val LightStudyColors = StudyPilotColors(
    success = SpLightAccent,
    warning = SpLightWarning,
    gold = Gold,
    border = SpLightBorder,
    elevated = SpLightWhite,
    isDark = false
)

private val DarkStudyColors = StudyPilotColors(
    success = SpDarkAccent,
    warning = SpDarkWarning,
    gold = Gold,
    border = SpDarkBorder,
    elevated = SpDarkElevated,
    isDark = true
)

private val LocalStudyColors = staticCompositionLocalOf { LightStudyColors }

val MaterialTheme.studyColors: StudyPilotColors
    @Composable
    @ReadOnlyComposable
    get() = LocalStudyColors.current

private val LightScheme = lightColorScheme(
    primary = SpLightAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E1DB),
    onPrimaryContainer = SpLightText,
    secondary = SpLightAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E1DB),
    onSecondaryContainer = SpLightText,
    tertiary = SpLightWarning,
    onTertiary = Color.White,
    error = SpLightError,
    onError = Color.White,
    errorContainer = Color(0xFFF3DDDA),
    onErrorContainer = Color(0xFF4A1F1B),
    background = SpLightBackground,
    onBackground = SpLightText,
    surface = SpLightCard,
    onSurface = SpLightText,
    surfaceVariant = SpLightBorder,
    onSurfaceVariant = SpLightTextSecondary,
    outline = Color(0xFFB3AFA4),
    outlineVariant = SpLightBorder,
    surfaceContainerLowest = SpLightWhite,
    surfaceContainerLow = Color(0xFFEDEAE3),
    surfaceContainer = SpLightCard,
    surfaceContainerHigh = SpLightCard,
    surfaceContainerHighest = SpLightBorder
)

private val DarkScheme = darkColorScheme(
    primary = SpDarkAccent,
    onPrimary = SpDarkBackground,
    primaryContainer = Color(0xFF2A3F34),
    onPrimaryContainer = SpDarkText,
    secondary = SpDarkAccent,
    onSecondary = SpDarkBackground,
    secondaryContainer = Color(0xFF2A3F34),
    onSecondaryContainer = SpDarkText,
    tertiary = SpDarkWarning,
    onTertiary = SpDarkBackground,
    error = SpDarkError,
    onError = SpDarkBackground,
    errorContainer = Color(0xFF4A2622),
    onErrorContainer = SpDarkText,
    background = SpDarkBackground,
    onBackground = SpDarkText,
    surface = SpDarkCard,
    onSurface = SpDarkText,
    surfaceVariant = SpDarkElevated,
    onSurfaceVariant = SpDarkTextSecondary,
    outline = Color(0xFF4A5556),
    outlineVariant = SpDarkBorder,
    surfaceContainerLowest = Color(0xFF0C1012),
    surfaceContainerLow = Color(0xFF182022),
    surfaceContainer = SpDarkCard,
    surfaceContainerHigh = SpDarkElevated,
    surfaceContainerHighest = Color(0xFF303A3B)
)

private val StudyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val StudyTypography = Typography(
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun StudyPilotTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
    }
    CompositionLocalProvider(LocalStudyColors provides (if (dark) DarkStudyColors else LightStudyColors)) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            shapes = StudyShapes,
            typography = StudyTypography,
            content = content
        )
    }
}
