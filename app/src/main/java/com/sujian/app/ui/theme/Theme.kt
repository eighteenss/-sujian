package com.sujian.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sujian.app.data.PersonalizationSettings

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
    personalizationSettings: PersonalizationSettings = PersonalizationSettings(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = if (darkTheme) colors else colors.personalized(personalizationSettings),
        typography = SuJianTypography,
        content = content
    )
}

private fun ColorScheme.personalized(settings: PersonalizationSettings): ColorScheme {
    val accent = themeColor(settings.selectedThemeId).adjustSaturation(settings.themeSaturation)
    val softAccent = surface.blendWith(accent, settings.themeTransparency.coerceIn(0f, 0.6f))
    return copy(
        primary = accent.darken(0.22f),
        primaryContainer = accent.copy(alpha = 1f),
        secondary = accent.darken(0.34f),
        tertiary = accent.darken(0.12f),
        surfaceVariant = softAccent,
        background = background.blendWith(accent, settings.themeTransparency * 0.45f)
    )
}

private fun themeColor(themeId: String): Color {
    return when (themeId) {
        "peach" -> Color(0xFFFFB7A5)
        "lemon" -> Color(0xFFFFE082)
        "lilac" -> Color(0xFFC8B6FF)
        "sky" -> Color(0xFF91D5FF)
        "rose" -> Color(0xFFFF9EB5)
        "sage" -> Color(0xFFA8D5BA)
        "apricot" -> Color(0xFFFFC89A)
        else -> Color(0xFF8FE3C0)
    }
}

private fun Color.adjustSaturation(factor: Float): Color {
    val gray = red * 0.299f + green * 0.587f + blue * 0.114f
    return Color(
        red = (gray + (red - gray) * factor).coerceIn(0f, 1f),
        green = (gray + (green - gray) * factor).coerceIn(0f, 1f),
        blue = (gray + (blue - gray) * factor).coerceIn(0f, 1f),
        alpha = alpha
    )
}

private fun Color.darken(amount: Float): Color {
    return Color(
        red = (red * (1f - amount)).coerceIn(0f, 1f),
        green = (green * (1f - amount)).coerceIn(0f, 1f),
        blue = (blue * (1f - amount)).coerceIn(0f, 1f),
        alpha = alpha
    )
}

private fun Color.blendWith(other: Color, amount: Float): Color {
    val ratio = amount.coerceIn(0f, 1f)
    return Color(
        red = red * (1f - ratio) + other.red * ratio,
        green = green * (1f - ratio) + other.green * ratio,
        blue = blue * (1f - ratio) + other.blue * ratio,
        alpha = alpha
    )
}
