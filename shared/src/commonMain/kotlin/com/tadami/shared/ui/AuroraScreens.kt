package com.tadami.shared.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tadami.shared.achievement.AchievementCatalog
import com.tadami.shared.achievement.AchievementCategory
import com.tadami.shared.achievement.AchievementDef
import com.tadami.shared.achievement.AchievementTracker
import com.tadami.shared.easteregg.AboutEasterEggPhase
import com.tadami.shared.easteregg.AboutEasterEggStateMachine
import com.tadami.shared.easteregg.LatticeCarrier
import com.tadami.shared.easteregg.LatticeProtocolState
import com.tadami.shared.easteregg.SecretHallMatcher
import com.tadami.shared.source.js.LnReaderPluginRuntime
import com.tadami.shared.source.local.LocalCatalogItem
import com.tadami.shared.source.local.LocalFileSystem
import com.tadami.shared.source.local.LocalMediaKind
import com.tadami.shared.source.local.LocalSourceCatalog
import com.tadami.shared.track.TrackerRegistry

@Composable
fun AuroraGlassCard(
    modifier: Modifier = Modifier,
    rimHighlight: Boolean = true,
    crimsonGlow: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val rimBrush = if (rimHighlight && palette.isDark) {
        Brush.verticalGradient(listOf(palette.glass.copy(alpha = 0.55f), Color.White.copy(alpha = 0.05f)))
    } else {
        Brush.verticalGradient(listOf(palette.glass, palette.glass))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .crimsonGlowContour(enabled = crimsonGlow, cornerRadius = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface.copy(alpha = if (palette.isDark) 0.84f else 0.96f))
            .border(1.dp, rimBrush, RoundedCornerShape(20.dp))
            .padding(18.dp),
    ) {
        content()
    }
}

@Composable
fun AuroraPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) palette.accent else palette.surface.copy(alpha = 0.88f),
            )
            .border(
                width = 1.dp,
                color = if (selected) palette.accent else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else palette.textSecondary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
fun AuroraHomeScreen(
    config: AuroraUiConfig,
    localBooks: List<LocalCatalogItem>,
    onOpenBrowse: () -> Unit,
    onOpenTitleCard: (String, String) -> Unit,
    onOpenProfile: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val sections = listOf("Anime", "Manga", "Novel")
    var selectedIdx by remember { mutableStateOf(2) }
    val crimsonActive = config.crimsonCardGlowEnabled || config.theme == AuroraAppTheme.VOID_RED

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Get in the robot, Shinji…",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                    )
                    CrimsonGlitchNickname(
                        text = "Reader",
                        enabled = config.crimsonGlitchNicknameEnabled || config.theme == AuroraAppTheme.VOID_RED,
                        color = palette.textPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                CrimsonAvatarFrame(
                    enabled = config.crimsonAvatarFrameEnabled || config.theme == AuroraAppTheme.VOID_RED,
                    size = 42.dp,
                    onClick = onOpenProfile,
                ) {
                    AuroraIcon(
                        kind = AuroraIconKind.ACHIEVEMENTS,
                        tint = Color.White,
                        size = 19.dp,
                    )
                }
            }
        }

        item {
            AuroraSegmentedSwitcher(
                items = sections,
                selectedIndex = selectedIdx,
                onSelect = { selectedIdx = it },
            )
        }

        item {
            AuroraGlassCard(
                rimHighlight = config.darkRimLightEnabled,
                crimsonGlow = crimsonActive,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.accent.copy(alpha = 0.16f))
                            .border(1.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        val icon = when (selectedIdx) {
                            0 -> AuroraIconKind.PLAYER
                            1 -> AuroraIconKind.MANGA
                            else -> AuroraIconKind.NOVEL
                        }
                        AuroraIcon(icon, palette.accent, 26.dp)
                    }
                    Text(
                        text = if (selectedIdx == 0) "Start watching" else "Start reading",
                        color = palette.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Add sources and find something interesting",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accent)
                            .clickable(onClick = onOpenBrowse),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Connect repository",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                            .clickable {
                                val first = localBooks.firstOrNull()
                                onOpenTitleCard(
                                    first?.title ?: "The Primeval Era",
                                    "Local novel source",
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (localBooks.isEmpty()) "Open Sample Title" else "Continue: ${localBooks.first().title}",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

@Composable
fun AuroraLibraryScreen(
    config: AuroraUiConfig,
    catalog: LocalSourceCatalog,
    fileSystem: LocalFileSystem,
    localBooks: List<LocalCatalogItem>,
    onRefresh: () -> Unit,
    onBookAdded: () -> Unit,
    onOpenTitleCard: (LocalCatalogItem) -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val sections = listOf("Anime", "Manga", "Novel")
    var selectedIdx by remember { mutableStateOf(2) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val crimsonActive = config.crimsonCardGlowEnabled || config.theme == AuroraAppTheme.VOID_RED

    val activeKind = when (selectedIdx) {
        0 -> LocalMediaKind.ANIME
        1 -> LocalMediaKind.MANGA
        else -> LocalMediaKind.NOVEL
    }
    val filtered = localBooks.filter {
        it.kind == activeKind &&
            (searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Titles",
                    color = palette.textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuroraTopIconButton(AuroraIconKind.SEARCH, { showSearch = !showSearch }, showSearch)
                    AuroraTopIconButton(AuroraIconKind.FILTER, onRefresh)
                    AuroraTopIconButton(AuroraIconKind.MORE, {
                        catalog.ensureAllDirectories()
                        val path = "${catalog.rootFor(LocalMediaKind.NOVEL)}/The Primeval Era.txt"
                        fileSystem.writeText(
                            path,
                            "Chapter 1: The Primeval Era\nSuccess is a shallow foundation built on luck and circumstance.\nTap any paragraph to save a quote or tap Play TTS for native iOS speech.",
                        )
                        onRefresh()
                        onBookAdded()
                    })
                }
            }
        }

        item {
            AuroraSegmentedSwitcher(
                items = sections,
                selectedIndex = selectedIdx,
                onSelect = { selectedIdx = it },
            )
        }

        if (showSearch) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search titles…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 110.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Σ(ಠ_ಠ)",
                        color = palette.textSecondary.copy(alpha = 0.85f),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Light,
                    )
                    Text(
                        text = "Category is empty",
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                    )
                }
            }
        } else {
            items(filtered) { item ->
                AuroraGlassCard(
                    rimHighlight = config.darkRimLightEnabled,
                    crimsonGlow = crimsonActive,
                    modifier = Modifier.clickable { onOpenTitleCard(item) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Local ${item.kind.folderName} source",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        AuroraIcon(AuroraIconKind.PLAY, palette.accent, 18.dp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

@Composable
fun AuroraUpdatesScreen(config: AuroraUiConfig) {
    val palette = LocalAuroraShellPalette.current
    val sections = listOf("Anime", "Manga", "Novel")
    var selectedIdx by remember { mutableStateOf(2) }
    var statusText by remember {
        mutableStateOf("Your library is up to date.\nTap refresh to check for new chapters.")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Updates",
                    color = palette.textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuroraTopIconButton(AuroraIconKind.REFRESH, {
                        statusText = "Checked local & LNReader sources — up to date."
                    })
                    AuroraTopIconButton(AuroraIconKind.DOWNLOAD, {}, highlighted = true)
                    AuroraTopIconButton(AuroraIconKind.MORE, {})
                }
            }
        }

        item {
            AuroraSegmentedSwitcher(
                items = sections,
                selectedIndex = selectedIdx,
                onSelect = { selectedIdx = it },
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 72.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.16f))
                        .border(1.dp, palette.accent.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    AuroraIcon(AuroraIconKind.UPDATES, palette.accent, 28.dp)
                }
                Text(
                    text = if (selectedIdx == 0) "No New Episodes" else "No New Chapters",
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = statusText,
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surface.copy(alpha = 0.90f))
                        .border(1.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .clickable {
                            statusText = "Library refresh complete."
                        }
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "Update Library",
                        color = palette.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

@Composable
fun AuroraBrowseScreen(
    config: AuroraUiConfig,
    achievements: AchievementTracker,
    onAchievementUnlocked: (AchievementDef) -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val sections = listOf("Anime", "Manga", "Novel")
    var selectedIdx by remember { mutableStateOf(2) }
    var subTabIdx by remember { mutableStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var jsOutput by remember { mutableStateOf<String?>(null) }
    var showSecretHall by remember { mutableStateOf(false) }
    val crimsonActive = config.crimsonCardGlowEnabled || config.theme == AuroraAppTheme.VOID_RED

    val subTabs = when (selectedIdx) {
        0 -> listOf("Anime Sources", "Feed", "Extensions")
        1 -> listOf("Manga Sources", "Feed", "Migrate")
        else -> listOf("Novel Sources", "Feed", "Extensions")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Browse",
                    color = palette.textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuroraTopIconButton(AuroraIconKind.SEARCH, { showSearch = !showSearch }, showSearch)
                    AuroraTopIconButton(AuroraIconKind.FILTER, {})
                    AuroraTopIconButton(AuroraIconKind.SETTINGS, {})
                }
            }
        }

        item {
            AuroraSegmentedSwitcher(
                items = sections,
                selectedIndex = selectedIdx,
                onSelect = { selectedIdx = it },
            )
        }

        item {
            AuroraSegmentedSwitcher(
                items = subTabs,
                selectedIndex = subTabIdx,
                onSelect = { subTabIdx = it },
            )
        }

        if (showSearch) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { next ->
                        query = next
                        if (SecretHallMatcher.isSecretHallQuery(next)) {
                            showSecretHall = true
                            achievements.unlock("secret_hall_unlocked")?.let(onAchievementUnlocked)
                        }
                    },
                    placeholder = { Text("Global search…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (showSecretHall) {
            item {
                AuroraGlassCard(crimsonGlow = crimsonActive) {
                    Text(
                        text = "✦ Secret Hall of Fame Unlocked",
                        color = palette.gold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        item {
            Text(
                text = "Other",
                color = palette.textSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
            )
        }

        item {
            val sourceName = when (selectedIdx) {
                0 -> "Local anime source"
                1 -> "Local manga source"
                else -> "Local novel source"
            }
            AuroraGlassCard(
                rimHighlight = config.darkRimLightEnabled,
                crimsonGlow = crimsonActive,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            AuroraIcon(AuroraIconKind.BOOK, palette.accent, 20.dp)
                        }
                        Column {
                            Text(
                                text = sourceName,
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Other • Files app",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                    }
                    Text(
                        text = "Latest",
                        color = palette.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            val runtime = LnReaderPluginRuntime()
                            jsOutput = runCatching {
                                runtime.loadPlugin(
                                    "module.exports = { popularNovels: function() { return [{ name: 'Shadow Slave', path: '/ss' }]; } };",
                                )
                                "LNReader JS OK: ${runtime.popularNovels(1).joinToString { it.name }}"
                            }.getOrElse { "Error: ${it.message}" }
                            runtime.close()
                        },
                    )
                }
            }
        }

        jsOutput?.let { msg ->
            item {
                AuroraGlassCard {
                    Text(msg, color = palette.cyan, fontSize = 13.sp)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

@Composable
fun AuroraMoreScreen(
    config: AuroraUiConfig,
    onConfigChange: (AuroraUiConfig) -> Unit,
    achievements: AchievementTracker,
    latticeState: LatticeProtocolState,
    onAchievementUnlocked: (AchievementDef) -> Unit,
    onOpenNovelReader: () -> Unit,
    onOpenMangaReader: () -> Unit,
    onOpenAnimePlayer: () -> Unit,
    onReplayStartup: () -> Unit = {},
) {
    val palette = LocalAuroraShellPalette.current
    var subView by remember { mutableStateOf("Menu") }
    var selectedCategory by remember { mutableStateOf<AchievementCategory?>(null) }
    val aboutEgg = remember { AboutEasterEggStateMachine() }
    var aboutPhase by remember { mutableStateOf(AboutEasterEggPhase.Idle) }
    var tapCounter by remember { mutableStateOf(0) }
    val crimsonActive = config.crimsonCardGlowEnabled || config.theme == AuroraAppTheme.VOID_RED

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (subView == "Menu") "More" else subView,
                    color = palette.textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (subView != "Menu") {
                    AuroraPill("← Back", false) { subView = "Menu" }
                }
            }
        }

        when (subView) {
            "Menu" -> {
                val menuRows = listOf(
                    Triple("History", AuroraIconKind.HISTORY) { subView = "Statistics" },
                    Triple("Settings", AuroraIconKind.SETTINGS) { subView = "Settings" },
                    Triple("Player Settings", AuroraIconKind.PLAYER, onOpenAnimePlayer),
                    Triple("Manga reader", AuroraIconKind.MANGA, onOpenMangaReader),
                    Triple("Novel Reader", AuroraIconKind.NOVEL, onOpenNovelReader),
                    Triple("Statistics", AuroraIconKind.STATS) { subView = "Statistics" },
                    Triple("Achievements", AuroraIconKind.ACHIEVEMENTS) { subView = "Achievements" },
                    Triple("Treasury", AuroraIconKind.TREASURY) { subView = "Treasury" },
                    Triple("Data & Storage", AuroraIconKind.STORAGE) { subView = "Settings" },
                    Triple("About", AuroraIconKind.INFO) { subView = "About" },
                )
                items(menuRows) { (label, icon, action) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.surface.copy(alpha = if (palette.isDark) 0.84f else 0.96f))
                            .border(
                                1.dp,
                                palette.glass.copy(alpha = if (palette.isDark) 0.45f else 0.12f),
                                RoundedCornerShape(18.dp),
                            )
                            .clickable(onClick = action)
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        AuroraIcon(icon, palette.accent, 20.dp)
                        Text(
                            text = label,
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            "Achievements" -> {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AuroraPill("All (${AchievementCatalog.all.size})", selectedCategory == null) {
                            selectedCategory = null
                        }
                        AchievementCategory.entries.forEach { cat ->
                            AuroraPill(cat.label, selectedCategory == cat) { selectedCategory = cat }
                        }
                    }
                }
                val list = achievements.allStates().filter {
                    selectedCategory == null || it.def.category == selectedCategory
                }
                items(list) { state ->
                    AuroraGlassCard(rimHighlight = state.isUnlocked) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (state.isUnlocked) "★ ${state.def.title}" else state.def.title,
                                    color = if (state.isUnlocked) palette.gold else palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${state.def.category.label} • ${state.progress}/${state.def.threshold}",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                )
                            }
                            Text(
                                text = "+${state.def.points} XP",
                                color = if (state.isUnlocked) palette.gold else palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            "Settings", "Treasury" -> {
                item {
                    AuroraGlassCard(crimsonGlow = crimsonActive) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Aurora Themes & Achievement Effects",
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AuroraAppTheme.entries.forEach { theme ->
                                    AuroraPill(theme.name.replace('_', ' '), config.theme == theme) {
                                        onConfigChange(config.copy(theme = theme))
                                        achievements.increment("theme_changer")?.let(onAchievementUnlocked)
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AuroraPill("Equip Full Crimson Set", config.theme == AuroraAppTheme.VOID_RED) {
                                    onConfigChange(
                                        config.copy(
                                            theme = AuroraAppTheme.VOID_RED,
                                            weepingVoidBackdropEnabled = true,
                                            crimsonCardGlowEnabled = true,
                                            crimsonAvatarFrameEnabled = true,
                                            crimsonGlitchNicknameEnabled = true,
                                        ),
                                    )
                                }
                                AuroraPill("Replay Startup", false, onReplayStartup)
                            }
                            AuroraToggleRow("Weeping Void Backdrop (Crimson LCL)", config.weepingVoidBackdropEnabled) {
                                onConfigChange(config.copy(weepingVoidBackdropEnabled = it))
                            }
                            AuroraToggleRow("Crimson Card Scanlines & Glitch", config.crimsonCardGlowEnabled) {
                                onConfigChange(config.copy(crimsonCardGlowEnabled = it))
                            }
                            AuroraToggleRow("Crimson Avatar Frame", config.crimsonAvatarFrameEnabled) {
                                onConfigChange(config.copy(crimsonAvatarFrameEnabled = it))
                            }
                            AuroraToggleRow("Crimson Glitch Nickname", config.crimsonGlitchNicknameEnabled) {
                                onConfigChange(config.copy(crimsonGlitchNicknameEnabled = it))
                            }
                            AuroraToggleRow("Animated Aurora Background", config.animatedAuroraBackground) {
                                onConfigChange(config.copy(animatedAuroraBackground = it))
                            }
                            AuroraToggleRow("Dark Rim Light", config.darkRimLightEnabled) {
                                onConfigChange(config.copy(darkRimLightEnabled = it))
                            }
                            AuroraToggleRow("Celestial Navbar (Aurora Heart)", config.showCelestialNavbar) {
                                onConfigChange(config.copy(showCelestialNavbar = it))
                            }
                            AuroraToggleRow("Circuit Navbar (Lattice)", config.showCircuitNavbar) {
                                onConfigChange(config.copy(showCircuitNavbar = it))
                            }
                            AuroraToggleRow("Tadami Startup Animation", config.playStartupAnimation) {
                                onConfigChange(config.copy(playStartupAnimation = it))
                            }
                        }
                    }
                }
            }

            "Statistics" -> {
                item {
                    AuroraGlassCard(crimsonGlow = crimsonActive) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Statistics", color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Unlocked: ${achievements.unlockedCount()} / ${AchievementCatalog.all.size} • XP: ${achievements.totalXp()}",
                                color = palette.gold,
                                fontSize = 14.sp,
                            )
                            Text(
                                text = "Trackers configured: ${TrackerRegistry.all.size} • Lattice carriers: ${latticeState.latchedCount()}/3",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            "About" -> {
                item {
                    AuroraGlassCard(crimsonGlow = crimsonActive) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Tadami v0.70-Crystal (iOS)", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("Logo taps: $tapCounter • Phase: ${aboutPhase.name}", color = palette.textSecondary, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AuroraPill("Tap Logo", true) {
                                    tapCounter += 1
                                    aboutPhase = aboutEgg.onPrimarySignal(tapCounter * 200L)
                                    achievements.increment("persistent_clicker")?.let(onAchievementUnlocked)
                                }
                                if (aboutPhase == AboutEasterEggPhase.Primed) {
                                    AuroraPill("Trigger Glyph Rain", true) {
                                        aboutEgg.onSecondarySignal((tapCounter + 1) * 200L)
                                        aboutEgg.advanceToPrologue()
                                        aboutPhase = aboutEgg.phase
                                    }
                                }
                                AuroraPill("Latch Lattice", false) {
                                    LatticeCarrier.entries.forEach { latticeState.latchCarrier(it) }
                                    achievements.unlock("lattice_resonance")?.let(onAchievementUnlocked)
                                }
                            }
                            if (aboutPhase == AboutEasterEggPhase.PrologueVisible) {
                                Text("✦ Prologue materialized.", color = palette.gold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

@Composable
private fun AuroraToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = palette.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
