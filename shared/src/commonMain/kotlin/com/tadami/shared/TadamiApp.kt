package com.tadami.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.tadami.shared.achievement.AchievementDef
import com.tadami.shared.achievement.AchievementTracker
import com.tadami.shared.core.createPlatformPreferenceStore
import com.tadami.shared.easteregg.LatticeProtocolState
import com.tadami.shared.source.local.LocalFileSystem
import com.tadami.shared.source.local.LocalMediaKind
import com.tadami.shared.source.local.LocalSourceCatalog
import com.tadami.shared.ui.AuroraBrowseScreen
import com.tadami.shared.ui.AuroraHomeScreen
import com.tadami.shared.ui.AuroraLibraryScreen
import com.tadami.shared.ui.AuroraMoreScreen
import com.tadami.shared.ui.AuroraShellTheme
import com.tadami.shared.ui.AuroraUiPreferences
import com.tadami.shared.ui.AuroraUpdatesScreen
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
    val mainPrefs = remember { createPlatformPreferenceStore("tadami_prefs") }
    val latticePrefs = remember { createPlatformPreferenceStore(LatticeProtocolState.STORE) }
    val uiPrefs = remember { AuroraUiPreferences(mainPrefs) }
    val achievements = remember { AchievementTracker(mainPrefs) }
    val latticeState = remember { LatticeProtocolState(latticePrefs) }
    val fileSystem = remember { LocalFileSystem() }
    val localCatalog = remember {
        LocalSourceCatalog(fileSystem).also { it.ensureAllDirectories() }
    }

    var uiConfig by remember { mutableStateOf(uiPrefs.load()) }
    var selectedTab by remember { mutableStateOf(AuroraTab.Home) }
    var bannerAchievement by remember { mutableStateOf<AchievementDef?>(null) }
    var localItems by remember {
        mutableStateOf(LocalMediaKind.entries.flatMap { localCatalog.scan(it) })
    }

    val refreshLocal: () -> Unit = {
        localItems = LocalMediaKind.entries.flatMap { localCatalog.scan(it) }
    }

    AuroraShellTheme(config = uiConfig) {
        val palette = LocalAuroraShellPalette.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.backgroundGradient),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
            ) {
                when (selectedTab) {
                    AuroraTab.Home -> AuroraHomeScreen(
                        config = uiConfig,
                        localBooks = localItems,
                        achievements = achievements,
                        onAchievementUnlocked = { bannerAchievement = it },
                        onOpenLibrary = { selectedTab = AuroraTab.Library },
                        onOpenAchievements = { selectedTab = AuroraTab.More },
                    )
                    AuroraTab.Library -> AuroraLibraryScreen(
                        config = uiConfig,
                        catalog = localCatalog,
                        fileSystem = fileSystem,
                        localBooks = localItems,
                        onRefresh = refreshLocal,
                        onBookAdded = {
                            achievements.increment("library_collector")?.let { bannerAchievement = it }
                        },
                    )
                    AuroraTab.Updates -> AuroraUpdatesScreen(config = uiConfig)
                    AuroraTab.Browse -> AuroraBrowseScreen(
                        config = uiConfig,
                        achievements = achievements,
                        onAchievementUnlocked = { bannerAchievement = it },
                    )
                    AuroraTab.More -> AuroraMoreScreen(
                        config = uiConfig,
                        onConfigChange = { next ->
                            uiConfig = next
                            uiPrefs.save(next)
                        },
                        achievements = achievements,
                        latticeState = latticeState,
                        onAchievementUnlocked = { bannerAchievement = it },
                    )
                }
            }

            bannerAchievement?.let { unlocked ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.surface.copy(alpha = 0.96f))
                        .border(1.5.dp, palette.gold, RoundedCornerShape(18.dp))
                        .clickable { bannerAchievement = null }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Column {
                        Text(
                            text = "★ Achievement Unlocked",
                            color = palette.gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${unlocked.title} (+${unlocked.points} XP)",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            val navBorderColor = when {
                uiConfig.showCelestialNavbar -> palette.gold
                uiConfig.showCircuitNavbar -> palette.cyan
                else -> palette.glass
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
                        width = if (uiConfig.showCelestialNavbar || uiConfig.showCircuitNavbar) 1.5.dp else 1.dp,
                        color = navBorderColor,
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
                                if (isSelected) palette.accent.copy(alpha = 0.22f) else palette.surface.copy(alpha = 0f),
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
