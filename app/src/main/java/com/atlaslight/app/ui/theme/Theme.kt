package com.atlaslight.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppTheme { Black, DarkBlue, Light }

private val BlackColors = darkColorScheme(
    primary = Color(0xFF7C5CFF),
    onPrimary = Color.White,
    secondary = Color(0xFF00E5C0),
    onSecondary = Color.Black,
    background = Color(0xFF0D0D0F),
    surface = Color(0xFF16161A),
    surfaceVariant = Color(0xFF1E1E24),
    onBackground = Color(0xFFE8E8ED),
    onSurface = Color(0xFFE8E8ED),
    onSurfaceVariant = Color(0xFFA0A0B0),
    outline = Color(0xFF2A2A32)
)

private val DarkBlueColors = darkColorScheme(
    primary = Color(0xFF4A9EFF),
    onPrimary = Color.White,
    secondary = Color(0xFF00D4FF),
    onSecondary = Color.Black,
    background = Color(0xFF0A1628),
    surface = Color(0xFF122038),
    surfaceVariant = Color(0xFF1A2C4A),
    onBackground = Color(0xFFE0E8F0),
    onSurface = Color(0xFFE0E8F0),
    onSurfaceVariant = Color(0xFF90A8C0),
    outline = Color(0xFF2A4060)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF5B4DFF),
    onPrimary = Color.White,
    secondary = Color(0xFF00A896),
    onSecondary = Color.White,
    background = Color(0xFFF5F5F7),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8E8EC),
    onBackground = Color(0xFF1A1A1E),
    onSurface = Color(0xFF1A1A1E),
    onSurfaceVariant = Color(0xFF606068),
    outline = Color(0xFFD0D0D8)
)

@Composable
fun AtlasTheme(
    theme: AppTheme = AppTheme.Black,
    content: @Composable () -> Unit
) {
    val colors = when (theme) {
        AppTheme.Black -> BlackColors
        AppTheme.DarkBlue -> DarkBlueColors
        AppTheme.Light -> LightColors
    }
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}