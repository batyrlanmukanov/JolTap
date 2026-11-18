package com.example.joltap.core.design
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.joltap.R
private val manrope = FontFamily(Font(R.font.manrope_300, FontWeight.Light), Font(R.font.manrope_400), Font(R.font.manrope_500, FontWeight.Medium), Font(R.font.manrope_600, FontWeight.SemiBold), Font(R.font.manrope_700, FontWeight.Bold))
private fun type(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(fontFamily = manrope, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)
private val typography = Typography(
 displayLarge=type(56,56,FontWeight.Light), displayMedium=type(40,42), displaySmall=type(36,40),
 headlineLarge=type(32,40), headlineMedium=type(26,34,FontWeight.SemiBold), headlineSmall=type(24,32),
 titleLarge=type(20,27,FontWeight.SemiBold), titleMedium=type(16,24,FontWeight.SemiBold), titleSmall=type(14,20,FontWeight.SemiBold),
 bodyLarge=type(16,24), bodyMedium=type(14,20), bodySmall=type(12,18),
 labelLarge=type(15,18,FontWeight.SemiBold), labelMedium=type(12,16,FontWeight.Medium), labelSmall=type(11,16,FontWeight.Medium))

@Composable
fun JolTapPalette(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) darkColorScheme(
        surfaceTint=Color(0xFF93B7A7), surfaceContainer=Color(0xFF252220), surfaceContainerHigh=Color(0xFF2F2B28), surfaceContainerHighest=Color(0xFF3A3532),
        secondary=Color(0xFF93B7A7), tertiary=Color(0xFFF6B448),
        primary = Color(0xFF93B7A7), onPrimary = Color(0xFF1B1917),
        background = Color(0xFF1B1917), surface = Color(0xFF252220),
        onBackground = Color(0xFFF3EFE9), onSurface = Color(0xFFF3EFE9),
        secondaryContainer = Color(0xFF30463C), onSecondaryContainer = Color(0xFFD5E7DD),
        surfaceVariant = Color(0xFF2F2B28), onSurfaceVariant = Color(0xFFB9B1A7),
        outline = Color(0xFF857C72), outlineVariant = Color(0xFF3A3532), error = Color(0xFFF08A80)
    ) else lightColorScheme(
        surfaceTint=Color(0xFF2C483D), surfaceContainer=Color(0xFFF3EFE8), surfaceContainerHigh=Color(0xFFECE6DD), surfaceContainerHighest=Color(0xFFE4DDD2),
        secondary=Color(0xFF416657), tertiary=Color(0xFF8A5900),
        primary = Color(0xFF2C483D), onPrimary = Color.White,
        background = Color(0xFFF3EFE8), surface = Color.White,
        onBackground = Color(0xFF1B1917), onSurface = Color(0xFF1B1917),
        secondaryContainer = Color(0xFFDCE9E0), onSecondaryContainer = Color(0xFF2C483D),
        surfaceVariant = Color(0xFFECE6DD), onSurfaceVariant = Color(0xFF5F5D6B),
        outline = Color(0xFF7A7886), outlineVariant = Color(0xFFE4DDD2), error = Color(0xFFB3261E)
    )
    MaterialTheme(colorScheme = colors, typography = typography) { content() }
}

