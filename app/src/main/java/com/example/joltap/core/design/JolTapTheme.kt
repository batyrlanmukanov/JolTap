package com.example.joltap.core.design
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun JolTapPalette(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) darkColorScheme(
        primary = Color(0xFF93B7A7), onPrimary = Color(0xFF1B1916),
        background = Color(0xFF1B1916), surface = Color(0xFF25221F),
        onBackground = Color(0xFFF8F2EA), onSurface = Color(0xFFF8F2EA),
        secondaryContainer = Color(0xFF30463C), onSecondaryContainer = Color(0xFFD5E7DD),
        surfaceVariant = Color(0xFF302C27), onSurfaceVariant = Color(0xFFC2B8AB),
        outline = Color(0xFF80786C), outlineVariant = Color(0xFF49433B), error = Color(0xFFFF9489)
    ) else lightColorScheme(
        primary = Color(0xFF2C483D), onPrimary = Color.White,
        background = Color(0xFFF2EFE8), surface = Color.White,
        onBackground = Color(0xFF1B1916), onSurface = Color(0xFF1B1916),
        secondaryContainer = Color(0xFFDCE9E0), onSecondaryContainer = Color(0xFF2C483D),
        surfaceVariant = Color(0xFFE8E2D8), onSurfaceVariant = Color(0xFF69645E),
        outline = Color(0xFF8B8692), outlineVariant = Color(0xFFE1DAD0), error = Color(0xFFB3261E)
    )
    MaterialTheme(colorScheme = colors) { content() }
}

