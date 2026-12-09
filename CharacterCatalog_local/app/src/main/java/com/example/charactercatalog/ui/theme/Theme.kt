package com.example.charactercatalog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF0B1323)
val SurfaceCard = Color(0xFF172337)
val SubtleText = Color(0xFF9AACBF)
val Accent = Color(0xFFB3F36B)
val AccentBlue = Color(0xFF83BDFF)

private val colors = darkColorScheme(
    primary = Accent,
    onPrimary = Ink,
    background = Ink,
    onBackground = Color(0xFFF4F8FF),
    surface = SurfaceCard,
    onSurface = Color(0xFFF4F8FF),
    surfaceVariant = Color(0xFF243248),
    onSurfaceVariant = SubtleText,
    outline = Color(0xFF3C4C60)
)

@Composable
fun CharacterCatalogTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
