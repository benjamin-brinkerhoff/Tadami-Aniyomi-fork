package com.tadami.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tadami.shared.ui.AuroraShellTheme
import com.tadami.shared.ui.LocalAuroraShellPalette

private enum class AuroraTab(val label: String) {
    Home("Home"),
    Library("Library"),
    Updates("Updates"),
    Browse("Browse"),
    More("More"),
}

@Composable
fun TadamiApp() {
    AuroraShellTheme {
        val palette = LocalAuroraShellPalette.current
        val platform = remember { getPlatform() }
        var selectedTab by remember { mutableStateOf(AuroraTab.Home) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.backgroundGradient),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Text(
                    text = "Tadami",
                    color = palette.textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Aurora UI • ${platform.name}",
                    color = palette.textSecondary,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.surface.copy(alpha = 0.85f))
                        .border(
                            width = 1.dp,
                            color = palette.glass,
                            shape = RoundedCornerShape(20.dp),
                        )
                        .padding(20.dp),
                ) {
                    Column {
                        Text(
                            text = selectedTab.label,
                            color = palette.accent,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Phase 1 Compose Multiplatform shell ready. " +
                                "Shared domain, SQLDelight, LNReader JS runtime, " +
                                "Aurora screens, achievements, and Easter eggs land in Phases 2–5.",
                            color = palette.textSecondary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.surface.copy(alpha = 0.92f))
                    .border(
                        width = 1.dp,
                        color = palette.glass,
                        shape = RoundedCornerShape(24.dp),
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuroraTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) palette.accent.copy(alpha = 0.2f) else palette.surface.copy(alpha = 0f),
                            )
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label,
                            color = if (isSelected) palette.accent else palette.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
