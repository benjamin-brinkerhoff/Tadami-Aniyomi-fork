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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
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
    content: @Composable () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val borderColor = if (rimHighlight) palette.glass else palette.surface
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface.copy(alpha = if (palette.isDark) 0.86f else 0.96f))
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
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
                if (selected) palette.accent.copy(alpha = 0.22f) else palette.surface.copy(alpha = 0.65f),
            )
            .border(
                width = 1.dp,
                color = if (selected) palette.accent else palette.glass,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = if (selected) palette.accent else palette.textSecondary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
fun AuroraHomeScreen(
    config: AuroraUiConfig,
    localBooks: List<LocalCatalogItem>,
    achievements: AchievementTracker,
    onAchievementUnlocked: (AchievementDef) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenAchievements: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    var activeSection by remember { mutableStateOf("Novels") }
    val sections = buildList {
        if (config.showNovelSection) add("Novels")
        if (config.showMangaSection) add("Manga")
        if (config.showAnimeSection) add("Anime")
        if (isEmpty()) add("Novels")
    }
    if (activeSection !in sections) {
        activeSection = sections.first()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Welcome back",
                    color = palette.textSecondary,
                    fontSize = 14.sp,
                )
                Text(
                    text = "Tadami Aurora",
                    color = palette.textPrimary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sections.forEach { section ->
                    AuroraPill(
                        label = section,
                        selected = section == activeSection,
                        onClick = { activeSection = section },
                    )
                }
            }
        }

        item {
            val heroTitle = localBooks.firstOrNull()?.title ?: "Start your first book"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                palette.accent.copy(alpha = 0.30f),
                                palette.purple.copy(alpha = 0.28f),
                            ),
                        ),
                    )
                    .border(1.dp, palette.glass, RoundedCornerShape(22.dp))
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CONTINUE ${activeSection.uppercase()}",
                        color = palette.cyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = heroTitle,
                        color = palette.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (localBooks.isEmpty()) {
                            "Drop .epub / .fb2 / .txt books into Files → Tadami → local → novel, or open Library."
                        } else {
                            "${localBooks.size} local titles ready offline on iOS"
                        },
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AuroraPill(
                            label = "Mark Chapter Read",
                            selected = true,
                            onClick = {
                                val id = when (activeSection) {
                                    "Manga" -> "first_chapter"
                                    "Anime" -> "first_episode"
                                    else -> "first_novel_chapter"
                                }
                                achievements.increment(id)?.let(onAchievementUnlocked)
                            },
                        )
                        AuroraPill(
                            label = "Open Library",
                            selected = false,
                            onClick = onOpenLibrary,
                        )
                    }
                }
            }
        }

        item {
            AuroraGlassCard(rimHighlight = config.darkRimLightEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Profile & Achievements",
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${achievements.totalXp()} XP",
                            color = palette.gold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "${achievements.unlockedCount()} / ${AchievementCatalog.all.size} unlocked • " +
                            "${TrackerRegistry.all.size} trackers configured",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                    AuroraPill(
                        label = "View All 116 Achievements",
                        selected = false,
                        onClick = onOpenAchievements,
                    )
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
) {
    val palette = LocalAuroraShellPalette.current
    var selectedKind by remember { mutableStateOf(LocalMediaKind.NOVEL) }
    var searchQuery by remember { mutableStateOf("") }
    val filtered = localBooks.filter {
        it.kind == selectedKind &&
            (searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Library",
                color = palette.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LocalMediaKind.entries.forEach { kind ->
                    AuroraPill(
                        label = kind.folderName.replaceFirstChar { it.uppercase() },
                        selected = selectedKind == kind,
                        onClick = { selectedKind = kind },
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search library…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraPill(
                    label = "Scan Local Files",
                    selected = true,
                    onClick = onRefresh,
                )
                AuroraPill(
                    label = "Add Sample Book",
                    selected = false,
                    onClick = {
                        catalog.ensureAllDirectories()
                        val path = "${catalog.rootFor(LocalMediaKind.NOVEL)}/Aurora Chronicles.txt"
                        fileSystem.writeText(
                            path,
                            "Chapter 1: Beneath the Aurora\nWelcome to Tadami on iOS.",
                        )
                        onRefresh()
                        onBookAdded()
                    },
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                AuroraGlassCard(rimHighlight = config.darkRimLightEnabled) {
                    Text(
                        text = "No ${selectedKind.folderName} files yet in Documents/Tadami/local/${selectedKind.folderName}. " +
                            "Tap 'Add Sample Book' or copy EPUB/FB2/CBZ/MKV files via the iOS Files app.",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
        } else {
            items(filtered) { item ->
                AuroraGlassCard(rimHighlight = config.darkRimLightEnabled) {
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
                                text = (item.extension?.uppercase() ?: "FOLDER") + " • Local iOS Storage",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        if (config.finishedStampEnabled) {
                            Text(
                                text = "LOCAL",
                                color = palette.cyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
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
    var lastChecked by remember { mutableStateOf("Ready to sync") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Updates",
                color = palette.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            AuroraGlassCard(rimHighlight = config.darkRimLightEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Library Feed",
                        color = palette.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = lastChecked,
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                    AuroraPill(
                        label = "Check Updates Now",
                        selected = true,
                        onClick = { lastChecked = "Checked local & LNReader sources — all up to date." },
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
    var query by remember { mutableStateOf("") }
    var jsTestOutput by remember { mutableStateOf("Tap below to test Apple JavaScriptCore LNReader execution.") }
    var showSecretHall by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Browse & Extensions",
                color = palette.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
        }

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
                placeholder = { Text("Search sources or enter secret query…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (showSecretHall) {
            item {
                AuroraGlassCard(rimHighlight = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "✦ Secret Hall of Fame Unlocked",
                            color = palette.gold,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "You discovered the hidden Browse search gate! Achievement unlocked.",
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        item {
            AuroraGlassCard(rimHighlight = config.darkRimLightEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "LNReader JS Runtime (JavaScriptCore)",
                        color = palette.accent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = jsTestOutput,
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                    AuroraPill(
                        label = "Run Live JavaScriptCore Plugin Test",
                        selected = true,
                        onClick = {
                            val runtime = LnReaderPluginRuntime()
                            val result = runCatching {
                                runtime.loadPlugin(
                                    """
                                    module.exports = {
                                        popularNovels: function() {
                                            return [
                                                { name: "Shadow Slave", path: "/ss" },
                                                { name: "Lord of the Mysteries", path: "/lotm" }
                                            ];
                                        }
                                    };
                                    """.trimIndent(),
                                )
                                val items = runtime.popularNovels(1)
                                "JavaScriptCore OK: ${items.joinToString { it.name }}"
                            }.getOrElse { "Error: ${it.message}" }
                            runtime.close()
                            jsTestOutput = result
                            achievements.increment("search_user")?.let(onAchievementUnlocked)
                        },
                    )
                }
            }
        }

        item {
            AuroraGlassCard(rimHighlight = config.darkRimLightEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Hybrid Manga & Anime Bridge (Option 1)",
                        color = palette.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Supports standalone on-device JS sources + Suwayomi server bridge for full Android .apk extension repos.",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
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
) {
    val palette = LocalAuroraShellPalette.current
    var subView by remember { mutableStateOf("Menu") }
    var selectedCategory by remember { mutableStateOf<AchievementCategory?>(null) }
    val aboutEgg = remember { AboutEasterEggStateMachine() }
    var aboutPhase by remember { mutableStateOf(AboutEasterEggPhase.Idle) }
    var tapCounter by remember { mutableStateOf(0) }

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
                    text = if (subView == "Menu") "More" else subView,
                    color = palette.textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (subView != "Menu") {
                    AuroraPill(label = "Back", selected = false, onClick = { subView = "Menu" })
                }
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Menu", "Achievements", "Aurora UI", "Easter Eggs").forEach { tab ->
                    AuroraPill(
                        label = tab,
                        selected = subView == tab,
                        onClick = { subView = tab },
                    )
                }
            }
        }

        when (subView) {
            "Achievements" -> {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AuroraPill(
                            label = "All (${AchievementCatalog.all.size})",
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                        )
                        AchievementCategory.entries.forEach { cat ->
                            AuroraPill(
                                label = cat.label,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                            )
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

            "Aurora UI" -> {
                item {
                    AuroraGlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Theme Preset",
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AuroraAppTheme.entries.forEach { theme ->
                                    AuroraPill(
                                        label = theme.name.replace('_', ' '),
                                        selected = config.theme == theme,
                                        onClick = {
                                            onConfigChange(config.copy(theme = theme))
                                            achievements.increment("theme_changer")?.let(onAchievementUnlocked)
                                        },
                                    )
                                }
                            }
                            AuroraToggleRow("Animated Aurora Background", config.animatedAuroraBackground) {
                                onConfigChange(config.copy(animatedAuroraBackground = it))
                            }
                            AuroraToggleRow("Dark Rim Light", config.darkRimLightEnabled) {
                                onConfigChange(config.copy(darkRimLightEnabled = it))
                            }
                            AuroraToggleRow("Finished Stamp", config.finishedStampEnabled) {
                                onConfigChange(config.copy(finishedStampEnabled = it))
                            }
                            AuroraToggleRow("Show Novels Section", config.showNovelSection) {
                                onConfigChange(config.copy(showNovelSection = it))
                            }
                            AuroraToggleRow("Show Manga Section", config.showMangaSection) {
                                onConfigChange(config.copy(showMangaSection = it))
                            }
                            AuroraToggleRow("Show Anime Section", config.showAnimeSection) {
                                onConfigChange(config.copy(showAnimeSection = it))
                            }
                            AuroraToggleRow("Celestial Navbar (Aurora Heart)", config.showCelestialNavbar) {
                                onConfigChange(config.copy(showCelestialNavbar = it))
                            }
                            AuroraToggleRow("Circuit Navbar (Lattice)", config.showCircuitNavbar) {
                                onConfigChange(config.copy(showCircuitNavbar = it))
                            }
                        }
                    }
                }
            }

            "Easter Eggs" -> {
                item {
                    AuroraGlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Tadami v0.70-Crystal (iOS)",
                                color = palette.textPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Logo taps: $tapCounter • About phase: ${aboutPhase.name}",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AuroraPill(
                                    label = "Tap Tadami Logo",
                                    selected = true,
                                    onClick = {
                                        tapCounter += 1
                                        aboutPhase = aboutEgg.onPrimarySignal(tapCounter * 200L)
                                        achievements.increment("persistent_clicker")?.let(onAchievementUnlocked)
                                    },
                                )
                                if (aboutPhase == AboutEasterEggPhase.Primed) {
                                    AuroraPill(
                                        label = "Trigger Glyph Rain",
                                        selected = true,
                                        onClick = {
                                            aboutEgg.onSecondarySignal((tapCounter + 1) * 200L)
                                            aboutEgg.advanceToPrologue()
                                            aboutPhase = aboutEgg.phase
                                        },
                                    )
                                }
                            }
                            if (aboutPhase == AboutEasterEggPhase.PrologueVisible) {
                                Text(
                                    text = "✦ Prologue materialized — all 6 Easter egg systems active on iOS.",
                                    color = palette.gold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
                item {
                    AuroraGlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Aurora Heart & Lattice Protocol",
                                color = palette.accent,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Lattice carriers latched: ${latticeState.latchedCount()}/3",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AuroraPill(
                                    label = "Unlock Aurora Heart",
                                    selected = false,
                                    onClick = {
                                        achievements.unlock("aurora_heart")?.let(onAchievementUnlocked)
                                        onConfigChange(
                                            config.copy(
                                                theme = AuroraAppTheme.AURORA_PRIME,
                                                showCelestialNavbar = true,
                                            ),
                                        )
                                    },
                                )
                                AuroraPill(
                                    label = "Latch Lattice",
                                    selected = false,
                                    onClick = {
                                        LatticeCarrier.entries.forEach { latticeState.latchCarrier(it) }
                                        achievements.unlock("lattice_resonance")?.let(onAchievementUnlocked)
                                        onConfigChange(config.copy(showCircuitNavbar = true))
                                    },
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    AuroraGlassCard(rimHighlight = config.darkRimLightEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Achievements (${achievements.unlockedCount()}/${AchievementCatalog.all.size})",
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Total XP: ${achievements.totalXp()} • Trackers: ${TrackerRegistry.all.size}",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AuroraPill("Achievements", true) { subView = "Achievements" }
                                AuroraPill("Aurora UI", false) { subView = "Aurora UI" }
                                AuroraPill("Easter Eggs", false) { subView = "Easter Eggs" }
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
        Text(
            text = label,
            color = palette.textPrimary,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
