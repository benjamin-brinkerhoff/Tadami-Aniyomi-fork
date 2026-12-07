package com.tadami.shared.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Immutable
data class AuroraShellPalette(
    val accent: Color,
    val cyan: Color,
    val purple: Color,
    val background: Color,
    val surface: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val glass: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean,
) {
    val backgroundGradient: Brush
        get() = Brush.verticalGradient(listOf(gradientStart, gradientEnd))
}

// Exact hex tokens mirrored from AuroraColorScheme.kt
object AuroraShellTokens {
    val AniviewElectricBlue = Color(0xFF0095FF)
    val AniviewCyan = Color(0xFF00E5FF)
    val AniviewPurple = Color(0xFF7C4DFF)
    val AniviewDarkBg = Color(0xFF0F1116)
    val AniviewSurface = Color(0xFF1A1D23)
    val AuroraDarkGradientStart = Color(0xFF1E1B4B)
    val AuroraAccentLight = Color(0xFF0076CB)
    val AuroraLightBg = Color(0xFFF8FAFC)
    val AuroraLightSurface = Color(0xFFFFFFFF)
    val AuroraLightGradientStart = Color(0xFFE0E7FF)

    val DarkPalette = AuroraShellPalette(
        accent = AniviewElectricBlue,
        cyan = AniviewCyan,
        purple = AniviewPurple,
        background = AniviewDarkBg,
        surface = AniviewSurface,
        gradientStart = AuroraDarkGradientStart,
        gradientEnd = AniviewDarkBg,
        glass = Color.White.copy(alpha = 0.14f),
        textPrimary = Color.White,
        textSecondary = Color(0xFF94A3B8),
        isDark = true,
    )

    val LightPalette = AuroraShellPalette(
        accent = AuroraAccentLight,
        cyan = AniviewCyan,
        purple = AniviewPurple,
        background = AuroraLightBg,
        surface = AuroraLightSurface,
        gradientStart = AuroraLightGradientStart,
        gradientEnd = AuroraLightBg,
        glass = Color(0x1A000000),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        isDark = false,
    )

    val DarkColorScheme = darkColorScheme(
        primary = AniviewElectricBlue,
        onPrimary = Color.White,
        secondary = AniviewCyan,
        onSecondary = Color.Black,
        tertiary = AniviewPurple,
        onTertiary = Color.White,
        background = AniviewDarkBg,
        onBackground = Color.White,
        surface = AniviewSurface,
        onSurface = Color.White,
        onSurfaceVariant = Color(0xFF94A3B8),
    )

    val LightColorScheme = lightColorScheme(
        primary = AuroraAccentLight,
        onPrimary = Color.White,
        secondary = AniviewCyan,
        onSecondary = Color.Black,
        tertiary = AniviewPurple,
        onTertiary = Color.White,
        background = AuroraLightBg,
        onBackground = Color(0xFF0F172A),
        surface = AuroraLightSurface,
        onSurface = Color(0xFF0F172A),
        onSurfaceVariant = Color(0xFF475569),
    )
}

val LocalAuroraShellPalette = staticCompositionLocalOf { AuroraShellTokens.DarkPalette }

@Composable
fun AuroraShellTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) AuroraShellTokens.DarkPalette else AuroraShellTokens.LightPalette
    val colorScheme = if (darkTheme) AuroraShellTokens.DarkColorScheme else AuroraShellTokens.LightColorScheme

    CompositionLocalProvider(LocalAuroraShellPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}
