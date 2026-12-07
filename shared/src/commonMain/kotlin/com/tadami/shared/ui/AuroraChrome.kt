package com.tadami.shared.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Exact midnight-sapphire Aurora ambient background matching Android Tadami's AuroraAmbientBackground.
 */
@Composable
fun AuroraAmbientBackdrop(
    config: AuroraUiConfig,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        if (config.theme != AuroraAppTheme.E_INK) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val topGlowColor = if (config.theme == AuroraAppTheme.AURORA_PRIME) {
                    Color(0xFF4C1D95).copy(alpha = 0.36f)
                } else {
                    Color(0xFF0A4D8C).copy(alpha = 0.38f)
                }
                val bottomGlowColor = if (config.theme == AuroraAppTheme.AURORA_PRIME) {
                    Color(0xFF78350F).copy(alpha = 0.22f)
                } else {
                    Color(0xFF0066CC).copy(alpha = 0.20f)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(topGlowColor, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.08f),
                        radius = size.width * 1.15f,
                    ),
                    radius = size.width * 1.15f,
                    center = Offset(size.width * 0.5f, size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(bottomGlowColor, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.92f),
                        radius = size.width * 0.95f,
                    ),
                    radius = size.width * 0.95f,
                    center = Offset(size.width * 0.5f, size.height * 0.92f),
                )
            }
        }
        content()
    }
}

/**
 * Full-width Aurora segmented media switcher (Anime | Manga | Novel) matching Android Tadami.
 */
@Composable
fun AuroraSegmentedSwitcher(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuroraShellPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF121822).copy(alpha = if (palette.isDark) 0.85f else 0.12f))
            .border(1.dp, Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.0f), RoundedCornerShape(22.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (selected) palette.accent else Color.Transparent)
                    .clickable { onSelect(idx) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (selected) Color.White else palette.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
fun AuroraTopIconButton(
    icon: AuroraIconKind,
    onClick: () -> Unit,
    highlighted: Boolean = false,
) {
    val palette = LocalAuroraShellPalette.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (highlighted) palette.accent else Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.08f),
            )
            .clickable(onClick = onClick)
            .padding(9.dp),
        contentAlignment = Alignment.Center,
    ) {
        AuroraIcon(
            kind = icon,
            tint = if (highlighted) Color.White else palette.textPrimary.copy(alpha = 0.85f),
            size = 18.dp,
        )
    }
}

@Composable
fun AuroraFloatingNavBar(
    tabs: List<Pair<String, AuroraIconKind>>,
    selectedIndex: Int,
    config: AuroraUiConfig,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuroraShellPalette.current
    val rimBrush = when {
        config.showCelestialNavbar -> Brush.verticalGradient(
            listOf(palette.gold.copy(alpha = 0.7f), palette.gold.copy(alpha = 0.25f)),
        )
        config.showCircuitNavbar -> Brush.verticalGradient(
            listOf(palette.cyan.copy(alpha = 0.7f), palette.cyan.copy(alpha = 0.25f)),
        )
        else -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.05f)),
        )
    }

    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF101620).copy(alpha = if (palette.isDark) 0.92f else 0.95f))
            .border(1.dp, rimBrush, RoundedCornerShape(28.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { idx, (label, icon) ->
            val selected = idx == selectedIndex
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selected) palette.accent.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                AuroraIcon(
                    kind = icon,
                    tint = if (selected) palette.accent else palette.textSecondary,
                    size = 19.dp,
                )
                Text(
                    text = label,
                    color = if (selected) palette.accent else palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}
