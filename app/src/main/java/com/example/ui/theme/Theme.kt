package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SnapTaskColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val blue: Color = BrandBlue,
    val indigo: Color = BrandIndigo,
    val cyan: Color = BrandCyan,
    val emerald: Color = BrandEmerald,
    val amber: Color = BrandAmber,
    val orange: Color = BrandOrange,
    val rose: Color = BrandRose,
    val purple: Color = BrandPurple,
    val yellow: Color = BrandYellow
)

val LocalSnapColors = staticCompositionLocalOf {
    SnapTaskColors(
        isDark = true,
        background = DarkBackground,
        surface = DarkSurface,
        surfaceElevated = DarkSurfaceVariant,
        border = DarkSurfaceBorder,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        textMuted = DarkTextMuted
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    secondary = BrandIndigo,
    onSecondary = Color.White,
    tertiary = BrandCyan,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkSurfaceBorder,
    error = BrandRose,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    secondary = BrandBlue,
    onSecondary = Color.White,
    tertiary = BrandCyan,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightSurfaceBorder,
    error = BrandRose,
    onError = Color.White
)

private val SnapShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SnapTaskTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val snapColors = if (darkTheme) {
        SnapTaskColors(
            isDark = true,
            background = DarkBackground,
            surface = DarkSurface,
            surfaceElevated = DarkSurfaceVariant,
            border = DarkSurfaceBorder,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            textMuted = DarkTextMuted
        )
    } else {
        SnapTaskColors(
            isDark = false,
            background = LightBackground,
            surface = LightSurface,
            surfaceElevated = LightSurfaceVariant,
            border = LightSurfaceBorder,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            textMuted = LightTextMuted
        )
    }

    CompositionLocalProvider(LocalSnapColors provides snapColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = SnapShapes,
            content = content
        )
    }
}
