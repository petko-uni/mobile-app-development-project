package dev.petko.md.project.composables.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Evergreen = Color(0xFF173F3B)
private val WarmCanvas = Color(0xFFF5F3EE)
private val Ink = Color(0xFF17211F)
private val MutedInk = Color(0xFF4F605B)
private val Amber = Color(0xFFE5A94B)

@Composable
internal fun HobbyLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Evergreen,
            onPrimary = Color.White,
            secondary = Amber,
            background = WarmCanvas,
            surface = Color.White,
            onSurface = Ink,
            onSurfaceVariant = MutedInk
        ),
        content = content
    )
}
