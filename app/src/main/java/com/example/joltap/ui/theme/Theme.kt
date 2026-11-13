package com.example.joltap.ui.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.example.joltap.core.design.JolTapPalette
/** Compatibility entry point: the app uses the design palette, never wallpaper colors. */
@Composable fun JolTapTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    JolTapPalette(darkTheme, content)
}
