package com.tadami.shared.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tadami.shared.player.NativeVideoSurface
import com.tadami.shared.reader.novel.NovelFontChoice
import com.tadami.shared.reader.novel.NovelReaderConfig
import com.tadami.shared.reader.novel.NovelTextParser
import com.tadami.shared.reader.novel.NovelThemePreset
import com.tadami.shared.reader.novel.NovelTtsEngine
import com.tadami.shared.ui.AuroraGlassCard
import com.tadami.shared.ui.AuroraPill
import com.tadami.shared.ui.LocalAuroraShellPalette

enum class MangaReadingMode(val label: String) {
    LTR("Left to Right"),
    RTL("Right to Left"),
    VERTICAL("Vertical"),
    WEBTOON("Webtoon"),
    CONTINUOUS_VERTICAL("Continuous Vertical"),
}

@Composable
fun AuroraNovelReaderScreen(
    title: String,
    rawContent: String,
    config: NovelReaderConfig,
    onConfigChange: (NovelReaderConfig) -> Unit,
    onQuoteSaved: (String) -> Unit,
    onChapterCompleted: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val tts = remember { NovelTtsEngine() }
    val paragraphs = remember(rawContent) { NovelTextParser.toParagraphs(rawContent) }
    var showChrome by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var ttsActive by remember { mutableStateOf(false) }
    var savedQuoteNotice by remember { mutableStateOf<String?>(null) }

    DisposableEffect(tts) {
        onDispose { tts.stop() }
    }

    val bgColor = Color(config.theme.bgHex)
    val textColor = Color(config.theme.textHex)
    val fontFamily = when (config.fontChoice) {
        NovelFontChoice.SERIF -> FontFamily.Serif
        NovelFontChoice.SANS -> FontFamily.SansSerif
        NovelFontChoice.MONO -> FontFamily.Monospace
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .clickable { showChrome = !showChrome }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    horizontal = config.horizontalPaddingDp.dp,
                    vertical = 64.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = title,
                    color = textColor,
                    fontSize = (config.fontSizeSp + 6).sp,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                )
            }
            itemsIndexed(paragraphs) { index, paragraph ->
                Text(
                    text = paragraph,
                    color = textColor,
                    fontSize = config.fontSizeSp.sp,
                    lineHeight = (config.fontSizeSp * config.lineHeightMultiplier).sp,
                    fontFamily = fontFamily,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onQuoteSaved(paragraph)
                            savedQuoteNotice = "Saved quote #${index + 1}"
                        },
                )
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                AuroraPill(
                    label = "Mark Chapter Complete",
                    selected = true,
                    onClick = onChapterCompleted,
                )
                Spacer(modifier = Modifier.height(96.dp))
            }
        }

        if (showChrome) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(palette.surface.copy(alpha = 0.94f))
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuroraPill(label = "← Back", selected = false, onClick = onClose)
                Text(
                    text = title,
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                AuroraPill(
                    label = if (showSettings) "Done" else "Aa",
                    selected = showSettings,
                    onClick = { showSettings = !showSettings },
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(palette.surface.copy(alpha = 0.95f))
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                savedQuoteNotice?.let { notice ->
                    Text(
                        text = "✦ $notice (tap any paragraph to save quotes)",
                        color = palette.gold,
                        fontSize = 12.sp,
                    )
                }

                if (showSettings) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NovelThemePreset.entries.forEach { preset ->
                            AuroraPill(
                                label = preset.label,
                                selected = config.theme == preset,
                                onClick = { onConfigChange(config.copy(theme = preset)) },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AuroraPill("A-", false) {
                            onConfigChange(config.copy(fontSizeSp = (config.fontSizeSp - 2).coerceAtLeast(13)))
                        }
                        AuroraPill("${config.fontSizeSp}sp", true) {}
                        AuroraPill("A+", false) {
                            onConfigChange(config.copy(fontSizeSp = (config.fontSizeSp + 2).coerceAtMost(30)))
                        }
                        NovelFontChoice.entries.forEach { choice ->
                            AuroraPill(choice.label, config.fontChoice == choice) {
                                onConfigChange(config.copy(fontChoice = choice))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "iOS TTS (${tts.availableVoiceCount()} voices)",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AuroraPill(
                            label = if (ttsActive) "Pause TTS" else "Play TTS",
                            selected = ttsActive,
                            onClick = {
                                if (ttsActive) {
                                    tts.pause()
                                    ttsActive = false
                                } else {
                                    tts.speak(paragraphs.joinToString("\n"), rate = config.ttsRate)
                                    ttsActive = true
                                }
                            },
                        )
                        AuroraPill(
                            label = "Stop",
                            selected = false,
                            onClick = {
                                tts.stop()
                                ttsActive = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuroraMangaReaderScreen(
    title: String,
    onChapterCompleted: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    var mode by remember { mutableStateOf(MangaReadingMode.RTL) }
    var cropBorders by remember { mutableStateOf(true) }
    var scale by remember { mutableStateOf(1f) }
    var page by remember { mutableStateOf(1) }
    val totalPages = 12

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 3.5f)
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .padding(if (cropBorders) 6.dp else 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AuroraGlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "$title — Page $page / $totalPages",
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Mode: ${mode.label} • Zoom: ${(scale * 100).toInt()}% • " +
                            "Crop borders: ${if (cropBorders) "ON" else "OFF"}",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = "Pinch to zoom. Drop .cbz / image folders into Files → Tadami → local → manga.",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(palette.surface.copy(alpha = 0.92f))
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AuroraPill("← Back", false, onClose)
            AuroraPill(if (cropBorders) "Crop: ON" else "Crop: OFF", cropBorders) {
                cropBorders = !cropBorders
            }
            AuroraPill("Reset Zoom", false) { scale = 1f }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(palette.surface.copy(alpha = 0.94f))
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MangaReadingMode.entries.forEach { m ->
                    AuroraPill(m.label, mode == m) { mode = m }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AuroraPill("Prev", false) { page = (page - 1).coerceAtLeast(1) }
                AuroraPill("Page $page/$totalPages", true) {}
                AuroraPill("Next", false) {
                    if (page < totalPages) {
                        page += 1
                    } else {
                        onChapterCompleted()
                    }
                }
            }
        }
    }
}

@Composable
fun AuroraAnimePlayerScreen(
    title: String,
    streamUrl: String,
    onEpisodeCompleted: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableStateOf(1.0f) }
    var subtitleTrack by remember { mutableStateOf("English (ASS/SSA)") }
    var skipNotice by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        NativeVideoSurface(
            url = streamUrl,
            isPlaying = isPlaying,
            playbackRate = speed,
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.65f))
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AuroraPill("← Back", false, onClose)
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            AuroraPill("Skip Intro +85s", true) {
                skipNotice = "Skipped +85s intro"
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.72f))
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            skipNotice?.let {
                Text(text = it, color = palette.cyan, fontSize = 12.sp)
            }
            Text(
                text = "Subtitles: $subtitleTrack • Engine: Native AVPlayer (libmpv hook ready)",
                color = Color.LightGray,
                fontSize = 12.sp,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuroraPill(if (isPlaying) "Pause" else "Play", isPlaying) { isPlaying = !isPlaying }
                listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { r ->
                    AuroraPill("${r}x", speed == r) { speed = r }
                }
                AuroraPill("Subs", false) {
                    subtitleTrack = if (subtitleTrack.startsWith("English")) "Off" else "English (ASS/SSA)"
                }
                AuroraPill("Finish Ep", false, onEpisodeCompleted)
            }
        }
    }
}
