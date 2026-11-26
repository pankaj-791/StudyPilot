package com.studypilot.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    secondary = Cyan,
    onSecondary = Navy900,
    tertiary = Blue,
    background = Navy900,
    onBackground = Color.White,
    surface = CardDark,
    onSurface = Color.White,
    surfaceVariant = Navy800,
    onSurfaceVariant = Color(0xFFB4BAD6),
    primaryContainer = Color(0xFF2A1F6B),
    onPrimaryContainer = Color.White
)

private val LightColors = lightColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    secondary = Color(0xFF0891B2),
    onSecondary = Color.White,
    tertiary = Blue,
    background = LightBg,
    onBackground = Navy900,
    surface = LightCard,
    onSurface = Navy900,
    surfaceVariant = Color(0xFFE8EAF6),
    onSurfaceVariant = Color(0xFF4A5070),
    primaryContainer = Color(0xFFE3DBFF),
    onPrimaryContainer = Navy900
)

private val StudyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun StudyPilotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = StudyShapes,
        content = content
    )
}
