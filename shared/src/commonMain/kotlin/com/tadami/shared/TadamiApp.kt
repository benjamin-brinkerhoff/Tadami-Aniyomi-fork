package com.tadami.shared

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.tadami.shared.reader.novel.NovelReaderPreferences
import com.tadami.shared.source.local.LocalFileSystem
import com.tadami.shared.source.local.LocalMediaKind
import com.tadami.shared.source.local.LocalSourceCatalog
import com.tadami.shared.ui.AuroraAmbientBackdrop
import com.tadami.shared.ui.AuroraBrowseScreen
import com.tadami.shared.ui.AuroraFloatingNavBar
import com.tadami.shared.ui.AuroraHomeScreen
import com.tadami.shared.ui.AuroraIconKind
import com.tadami.shared.ui.AuroraLibraryScreen
import com.tadami.shared.ui.AuroraMoreScreen
import com.tadami.shared.ui.AuroraShellTheme
import com.tadami.shared.ui.AuroraTitleCardScreen
import com.tadami.shared.ui.AuroraUiPreferences
import com.tadami.shared.ui.AuroraUpdatesScreen
import com.tadami.shared.ui.LocalAuroraShellPalette
import com.tadami.shared.ui.TadamiStartupOverlay
import com.tadami.shared.ui.reader.AuroraAnimePlayerScreen
import com.tadami.shared.ui.reader.AuroraMangaReaderScreen
import com.tadami.shared.ui.reader.AuroraNovelReaderScreen

private sealed class ActiveOverlay {
    data class TitleCard(val title: String, val source: String, val content: String) : ActiveOverlay()
    data class Novel(val title: String, val content: String) : ActiveOverlay()
    data class Manga(val title: String) : ActiveOverlay()
    data class Anime(val title: String, val url: String) : ActiveOverlay()
}

private const val SAMPLE_NOVEL_TEXT = """
Chapter 1: The Primeval Era

Success is a shallow foundation built on luck and circumstance. Failure, accumulated and stacked like endless bodies in a mass grave, forges the deepest roots into unshakable mastery.

Tap any paragraph to save a quote and progress the Inkwell achievement. Tap anywhere to toggle Aurora typography settings or start native iOS AVSpeechSynthesizer TTS.
"""

@Composable
fun TadamiApp() {
    val mainPrefs = remember { createPlatformPreferenceStore("tadami_prefs") }
    val latticePrefs = remember { createPlatformPreferenceStore(LatticeProtocolState.STORE) }
    val uiPrefs = remember { AuroraUiPreferences(mainPrefs) }
    val novelPrefs = remember { NovelReaderPreferences(mainPrefs) }
    val achievements = remember { AchievementTracker(mainPrefs) }
    val latticeState = remember { LatticeProtocolState(latticePrefs) }
    val fileSystem = remember { LocalFileSystem() }
    val localCatalog = remember {
        LocalSourceCatalog(fileSystem).also { it.ensureAllDirectories() }
    }

    var uiConfig by remember { mutableStateOf(uiPrefs.load()) }
    var novelConfig by remember { mutableStateOf(novelPrefs.load()) }
    var selectedTabIndex by remember { mutableStateOf(0) }
    var bannerAchievement by remember { mutableStateOf<AchievementDef?>(null) }
    var activeOverlay by remember { mutableStateOf<ActiveOverlay?>(null) }
    var showStartupAnim by remember { mutableStateOf(uiConfig.playStartupAnimation) }
    var localItems by remember {
        mutableStateOf(LocalMediaKind.entries.flatMap { localCatalog.scan(it) })
    }

    val refreshLocal: () -> Unit = {
        localItems = LocalMediaKind.entries.flatMap { localCatalog.scan(it) }
    }

    val navTabs = remember {
        listOf(
            "Home" to AuroraIconKind.HOME,
            "Titles" to AuroraIconKind.TITLES,
            "Updates" to AuroraIconKind.UPDATES,
            "Browse" to AuroraIconKind.BROWSE,
            "More" to AuroraIconKind.MORE,
        )
    }

    AuroraShellTheme(config = uiConfig) {
        val palette = LocalAuroraShellPalette.current

        Box(modifier = Modifier.fillMaxSize()) {
            when (val overlay = activeOverlay) {
                is ActiveOverlay.TitleCard -> {
                    AuroraTitleCardScreen(
                        title = overlay.title,
                        sourceLabel = overlay.source,
                        description = overlay.content.take(260),
                        chapterCount = 10,
                        onStartReading = {
                            activeOverlay = ActiveOverlay.Novel(overlay.title, overlay.content)
                        },
                        onClose = { activeOverlay = null },
                    )
                }

                is ActiveOverlay.Novel -> {
                    AuroraNovelReaderScreen(
                        title = overlay.title,
                        rawContent = overlay.content,
                        config = novelConfig,
                        onConfigChange = { next ->
                            novelConfig = next
                            novelPrefs.save(next)
                        },
                        onQuoteSaved = {
                            achievements.increment("save_5_quotes")?.let { bannerAchievement = it }
                        },
                        onChapterCompleted = {
                            achievements.increment("first_novel_chapter")?.let { bannerAchievement = it }
                        },
                        onClose = { activeOverlay = null },
                    )
                }

                is ActiveOverlay.Manga -> {
                    AuroraMangaReaderScreen(
                        title = overlay.title,
                        onChapterCompleted = {
                            achievements.increment("first_chapter")?.let { bannerAchievement = it }
                        },
                        onClose = { activeOverlay = null },
                    )
                }

                is ActiveOverlay.Anime -> {
                    AuroraAnimePlayerScreen(
                        title = overlay.title,
                        streamUrl = overlay.url,
                        onEpisodeCompleted = {
                            achievements.increment("first_episode")?.let { bannerAchievement = it }
                        },
                        onClose = { activeOverlay = null },
                    )
                }

                null -> {
                    AuroraAmbientBackdrop(config = uiConfig) {
                        AnimatedContent(
                            targetState = selectedTabIndex,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                            },
                            label = "auroraTabContent",
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        ) { tabIdx ->
                            when (tabIdx) {
                                0 -> AuroraHomeScreen(
                                    config = uiConfig,
                                    localBooks = localItems,
                                    onOpenBrowse = { selectedTabIndex = 3 },
                                    onOpenTitleCard = { title, source ->
                                        val first = localItems.firstOrNull { it.kind == LocalMediaKind.NOVEL }
                                        val text = first?.let { fileSystem.readText(it.path) } ?: SAMPLE_NOVEL_TEXT
                                        activeOverlay = ActiveOverlay.TitleCard(title, source, text)
                                    },
                                    onOpenProfile = { selectedTabIndex = 4 },
                                )
                                1 -> AuroraLibraryScreen(
                                    config = uiConfig,
                                    catalog = localCatalog,
                                    fileSystem = fileSystem,
                                    localBooks = localItems,
                                    onRefresh = refreshLocal,
                                    onBookAdded = {
                                        achievements.increment("library_collector")?.let { bannerAchievement = it }
                                    },
                                    onOpenTitleCard = { item ->
                                        val text = fileSystem.readText(item.path) ?: SAMPLE_NOVEL_TEXT
                                        activeOverlay = ActiveOverlay.TitleCard(
                                            title = item.title,
                                            source = "Local ${item.kind.folderName} source",
                                            content = text,
                                        )
                                    },
                                )
                                2 -> AuroraUpdatesScreen(config = uiConfig)
                                3 -> AuroraBrowseScreen(
                                    config = uiConfig,
                                    achievements = achievements,
                                    onAchievementUnlocked = { bannerAchievement = it },
                                )
                                else -> AuroraMoreScreen(
                                    config = uiConfig,
                                    onConfigChange = { next ->
                                        uiConfig = next
                                        uiPrefs.save(next)
                                    },
                                    achievements = achievements,
                                    latticeState = latticeState,
                                    onAchievementUnlocked = { bannerAchievement = it },
                                    onOpenNovelReader = {
                                        val first = localItems.firstOrNull { it.kind == LocalMediaKind.NOVEL }
                                        val text = first?.let { fileSystem.readText(it.path) } ?: SAMPLE_NOVEL_TEXT
                                        activeOverlay = ActiveOverlay.Novel(first?.title ?: "The Primeval Era", text)
                                    },
                                    onOpenMangaReader = {
                                        activeOverlay = ActiveOverlay.Manga("Sample Manga")
                                    },
                                    onOpenAnimePlayer = {
                                        val video = localItems.firstOrNull { it.kind == LocalMediaKind.ANIME }
                                        activeOverlay = ActiveOverlay.Anime(video?.title ?: "Player", video?.path ?: "")
                                    },
                                    onReplayStartup = { showStartupAnim = true },
                                )
                            }
                        }

                        AuroraFloatingNavBar(
                            tabs = navTabs,
                            selectedIndex = selectedTabIndex,
                            config = uiConfig,
                            onSelect = { selectedTabIndex = it },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }

            if (showStartupAnim) {
                TadamiStartupOverlay(
                    config = uiConfig,
                    onFinished = { showStartupAnim = false },
                )
            }

            bannerAchievement?.let { unlocked ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.surface.copy(alpha = 0.96f))
                        .border(1.5.dp, palette.gold, RoundedCornerShape(18.dp))
                        .clickable { bannerAchievement = null }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Column {
                        Text("★ Achievement Unlocked", color = palette.gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${unlocked.title} (+${unlocked.points} XP)",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
