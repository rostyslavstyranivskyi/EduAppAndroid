package com.eduapp.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Brand Colors ─────────────────────────────────────────────────────────────
val EduBlue       = Color(0xFF1A73E8)
val EduBlueDark   = Color(0xFF0D47A1)
val EduBlueLight  = Color(0xFFE8F0FE)
val EduTeal       = Color(0xFF00897B)
val EduAmber      = Color(0xFFFFB300)
val EduRed        = Color(0xFFE53935)
val EduGreen      = Color(0xFF43A047)
val EduSurface    = Color(0xFFF8F9FF)
val EduOnSurface  = Color(0xFF1C1B1F)
val EduGray       = Color(0xFF6B7280)
val EduBorder     = Color(0xFFE5E7EB)

private val LightColorScheme = lightColorScheme(
    primary         = EduBlue,
    onPrimary       = Color.White,
    primaryContainer = EduBlueLight,
    onPrimaryContainer = EduBlueDark,
    secondary       = EduTeal,
    onSecondary     = Color.White,
    tertiary        = EduAmber,
    background      = EduSurface,
    onBackground    = EduOnSurface,
    surface         = Color.White,
    onSurface       = EduOnSurface,
    surfaceVariant  = Color(0xFFF1F3F9),
    error           = EduRed,
    outline         = EduBorder
)

@Composable
fun EduAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
