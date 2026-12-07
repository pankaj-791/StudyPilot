package com.studypilot.app.ui.theme

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/** Shared spacing and size tokens. */
object Dimens {
    val ScreenPadding = 20.dp
    val CardPadding = 16.dp
    val Gap = 12.dp
    val ButtonHeight = 48.dp
    val IconSize = 24.dp
    val SmallIcon = 20.dp
    val BorderWidth = 1.dp
}

private val LightScheme: ColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E1DB),
    onPrimaryContainer = LightTextPrimary,
    secondary = LightAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E1DB),
    onSecondaryContainer = LightTextPrimary,
    tertiary = LightWarning,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0E3CC),
    onTertiaryContainer = LightTextPrimary,
    error = LightError,
    onError = Color.White,
    errorContainer = Color(0xFFF3DDDA),
    onErrorContainer = Color(0xFF4A1F1B),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightBorder,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFB3AFA4),
    outlineVariant = LightBorder,
    inverseSurface = LightTextPrimary,
    inverseOnSurface = LightBackground,
    inversePrimary = Color(0xFF9DB5A3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0EEE8),
    surfaceContainer = LightCard,
    surfaceContainerHigh = Color(0xFFEDEAE3),
    surfaceContainerHighest = LightCard
)

private val DarkScheme: ColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkBackground,
    primaryContainer = Color(0xFF2A3F34),
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkAccent,
    onSecondary = DarkBackground,
    secondaryContainer = Color(0xFF2A3F34),
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkWarning,
    onTertiary = DarkBackground,
    tertiaryContainer = Color(0xFF4A3A1F),
    onTertiaryContainer = DarkTextPrimary,
    error = DarkError,
    onError = DarkBackground,
    errorContainer = Color(0xFF4A2622),
    onErrorContainer = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF4A5556),
    outlineVariant = DarkBorder,
    inverseSurface = DarkTextPrimary,
    inverseOnSurface = DarkBackground,
    inversePrimary = LightAccent,
    surfaceContainerLowest = Color(0xFF0C1012),
    surfaceContainerLow = Color(0xFF182022),
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkElevated,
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

private val LocalStudyColors = staticCompositionLocalOf { LightStudyColors }

/** Extra colours: MaterialTheme.studyColors.success / warning / gold / border / elevated. */
val MaterialTheme.studyColors: StudyPilotColors
    @Composable
    @ReadOnlyComposable
    get() = LocalStudyColors.current

/** Lets any screen read or change the saved theme mode (used by Settings in a later step). */
class ThemeController(val mode: ThemeMode, val setMode: (ThemeMode) -> Unit)

val LocalThemeController = staticCompositionLocalOf { ThemeController(ThemeMode.SYSTEM) { } }

/** Saves the chosen theme so it survives a restart. */
object ThemePrefs {
    private const val FILE = "studypilot_prefs"
    private const val KEY = "theme_mode"

    fun load(context: Context): ThemeMode =
        ThemeMode.fromKey(context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null))

    fun save(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, mode.key).apply()
    }
}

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
