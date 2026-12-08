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
    val AniviewDarkBg = Color(0xFF090E16)
    val AniviewSurface = Color(0xFF131B26)
    val AuroraDarkGradientStart = Color(0xFF0A4D8C)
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
        glass = Color.White.copy(alpha = 0.14f),
        textPrimary = Color.White,
        textSecondary = Color(0xFF94A3B8),
        isDark = true,
    )

    /**
     * Exact Void Red (Crimson) palette from upstream VoidRedColorScheme.kt.
     */
    val VoidRedPalette = AuroraShellPalette(
        accent = Color(0xFFB0003C),
        cyan = Color(0xFFE0407E),
        purple = Color(0xFF7A0026),
        gold = Color(0xFFFF4D6D),
        background = Color(0xFF050001),
        surface = Color(0xFF16060D),
        gradientStart = Color(0xFF400014),
        gradientEnd = Color(0xFF050001),
        glass = Color(0xFFB0003C).copy(alpha = 0.34f),
        textPrimary = Color(0xFFF0E2E8),
        textSecondary = Color(0xFFCCB4BE),
        isDark = true,
    )

    val AuroraPrimePalette = DarkPalette.copy(
        accent = AuroraPrimeAccent,
        purple = Color(0xFFB388FF),
        background = Color(0xFF090B14),
        surface = Color(0xFF171326),
        gradientStart = AuroraPrimeGradientStart,
        gradientEnd = Color(0xFF090B14),
        glass = AuroraPrimeAccent.copy(alpha = 0.25f),
    )

    val EventHorizonPalette = DarkPalette.copy(
        accent = Color(0xFF8B5CF6),
        cyan = Color(0xFF38BDF8),
        purple = Color(0xFFC084FC),
        background = Color(0xFF06060E),
        surface = Color(0xFF131124),
        gradientStart = Color(0xFF2E1065),
        gradientEnd = Color(0xFF06060E),
        glass = Color(0xFF8B5CF6).copy(alpha = 0.28f),
    )

    val LatticeProtocolPalette = DarkPalette.copy(
        accent = Color(0xFF0095AE),
        cyan = Color(0xFF22D3EE),
        purple = Color(0xFFFFA726),
        gold = Color(0xFFFFA726),
        background = Color(0xFF040A0E),
        surface = Color(0xFF0D1B22),
        gradientStart = Color(0xFF083344),
        gradientEnd = Color(0xFF040A0E),
        glass = Color(0xFF0095AE).copy(alpha = 0.30f),
    )

    val OnyxGoldPalette = DarkPalette.copy(
        accent = Color(0xFFD4AF37),
        cyan = Color(0xFFF3E5AB),
        purple = Color(0xFF8C6D1F),
        gold = Color(0xFFFACC15),
        background = Color(0xFF08080A),
        surface = Color(0xFF161518),
        gradientStart = Color(0xFF2C230D),
        gradientEnd = Color(0xFF08080A),
        glass = Color(0xFFD4AF37).copy(alpha = 0.26f),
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
            config.theme == AuroraAppTheme.VOID_RED -> VoidRedPalette
            config.theme == AuroraAppTheme.AURORA_PRIME -> AuroraPrimePalette
            config.theme == AuroraAppTheme.EVENT_HORIZON -> EventHorizonPalette
            config.theme == AuroraAppTheme.LATTICE_PROTOCOL -> LatticeProtocolPalette
            config.theme == AuroraAppTheme.ONYX_GOLD -> OnyxGoldPalette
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
