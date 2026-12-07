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
    val gold: Color,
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

object AuroraShellTokens {
    val AniviewElectricBlue = Color(0xFF0095FF)
    val AniviewCyan = Color(0xFF00E5FF)
    val AniviewPurple = Color(0xFF7C4DFF)
    val AchievementGold = Color(0xFFFACC15)
    val AniviewDarkBg = Color(0xFF0F1116)
    val AniviewSurface = Color(0xFF1A1D23)
    val AuroraDarkGradientStart = Color(0xFF1E1B4B)
    val AuroraPrimeGradientStart = Color(0xFF2B1055)
    val AuroraPrimeAccent = Color(0xFFFFC857)
    val AuroraAccentLight = Color(0xFF0076CB)
    val AuroraLightBg = Color(0xFFF8FAFC)
    val AuroraLightSurface = Color(0xFFFFFFFF)
    val AuroraLightGradientStart = Color(0xFFE0E7FF)

    val DarkPalette = AuroraShellPalette(
        accent = AniviewElectricBlue,
        cyan = AniviewCyan,
        purple = AniviewPurple,
        gold = AchievementGold,
        background = AniviewDarkBg,
        surface = AniviewSurface,
        gradientStart = AuroraDarkGradientStart,
        gradientEnd = AniviewDarkBg,
        glass = Color.White.copy(alpha = 0.16f),
        textPrimary = Color.White,
        textSecondary = Color(0xFF94A3B8),
        isDark = true,
    )

    val AuroraPrimePalette = DarkPalette.copy(
        accent = AuroraPrimeAccent,
        purple = Color(0xFFB388FF),
        gradientStart = AuroraPrimeGradientStart,
        gradientEnd = Color(0xFF090B14),
        glass = AuroraPrimeAccent.copy(alpha = 0.25f),
    )

    val AmoledPalette = DarkPalette.copy(
        background = Color.Black,
        surface = Color(0xFF0C0E12),
        gradientStart = Color(0xFF0A0D18),
        gradientEnd = Color.Black,
    )

    val EInkPalette = AuroraShellPalette(
        accent = Color.Black,
        cyan = Color.DarkGray,
        purple = Color.Black,
        gold = Color.Black,
        background = Color.White,
        surface = Color.White,
        gradientStart = Color.White,
        gradientEnd = Color.White,
        glass = Color.Black,
        textPrimary = Color.Black,
        textSecondary = Color(0xFF333333),
        isDark = false,
    )

    val LightPalette = AuroraShellPalette(
        accent = AuroraAccentLight,
        cyan = AniviewCyan,
        purple = AniviewPurple,
        gold = Color(0xFFD97706),
        background = AuroraLightBg,
        surface = AuroraLightSurface,
        gradientStart = AuroraLightGradientStart,
        gradientEnd = AuroraLightBg,
        glass = Color(0x1F000000),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        isDark = false,
    )

    fun resolvePalette(config: AuroraUiConfig, systemDark: Boolean): AuroraShellPalette {
        return when {
            config.theme == AuroraAppTheme.E_INK -> EInkPalette
            config.theme == AuroraAppTheme.AURORA_PRIME -> AuroraPrimePalette
            config.theme == AuroraAppTheme.AMOLED || config.darkAmoled -> AmoledPalette
            systemDark -> DarkPalette
            else -> LightPalette
        }
    }
}

val LocalAuroraShellPalette = staticCompositionLocalOf { AuroraShellTokens.DarkPalette }

@Composable
fun AuroraShellTheme(
    config: AuroraUiConfig = AuroraUiConfig(),
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = AuroraShellTokens.resolvePalette(config, darkTheme)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            secondary = palette.cyan,
            tertiary = palette.purple,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            secondary = palette.cyan,
            tertiary = palette.purple,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
        )
    }

    CompositionLocalProvider(LocalAuroraShellPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}
