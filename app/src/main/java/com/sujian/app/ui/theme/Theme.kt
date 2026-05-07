package com.sujian.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF315B52),
    onPrimary = Color.White,
    secondary = Color(0xFF8A5A44),
    tertiary = Color(0xFFD49B2A),
    background = Color(0xFFF8F6F0),
    surface = Color(0xFFFFFCF6),
    surfaceVariant = Color(0xFFE5DED2),
    onSurface = Color(0xFF24211E),
    onSurfaceVariant = Color(0xFF5D564E)
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF9ED5C5),
    onPrimary = Color(0xFF07372E),
    secondary = Color(0xFFE4B9A2),
    tertiary = Color(0xFFEBC16A),
    background = Color(0xFF171918),
    surface = Color(0xFF202321),
    surfaceVariant = Color(0xFF494E4A),
    onSurface = Color(0xFFE8E4DC),
    onSurfaceVariant = Color(0xFFCBC5BB)
)

@Composable
fun SuJianTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SuJianTypography,
        content = content
    )
}
