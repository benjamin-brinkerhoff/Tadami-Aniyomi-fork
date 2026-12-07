package com.tadami.shared.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Exact Aurora Title Card detail screen matching Android Tadami's "Title card" & "Title card 2" screenshots.
 */
@Composable
fun AuroraTitleCardScreen(
    title: String,
    sourceLabel: String,
    description: String,
    chapterCount: Int,
    onStartReading: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    var inLibrary by remember { mutableStateOf(true) }

    AuroraAmbientBackdrop(config = AuroraUiConfig()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF1D3557),
                                    Color(0xFF0F1B2D),
                                    palette.background,
                                ),
                            ),
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AuroraTopIconButton(icon = AuroraIconKind.HOME, onClick = onClose)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AuroraTopIconButton(icon = AuroraIconKind.SYNC, onClick = {})
                            AuroraTopIconButton(icon = AuroraIconKind.MORE, onClick = {})
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "★ N/A   •   Ongoing   •   $chapterCount chapters",
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF38BDF8), palette.accent),
                                    ),
                                )
                                .clickable(onClick = onStartReading),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AuroraIcon(AuroraIconKind.PLAY, Color.White, 16.dp)
                                Text(
                                    text = "Start",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            item {
                AuroraGlassCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("RATING", color = palette.textSecondary, fontSize = 10.sp)
                                Text("★ N/A", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("CHAPTERS", color = palette.textSecondary, fontSize = 10.sp)
                                Text("$chapterCount", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("PROGRESS", color = palette.textSecondary, fontSize = 10.sp)
                                Text("0/$chapterCount", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("UPDATE", color = palette.textSecondary, fontSize = 10.sp)
                                Text("Soon", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("SOURCE", color = palette.textSecondary, fontSize = 10.sp)
                                Text(sourceLabel, color = Color.White, fontSize = 13.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.accent.copy(alpha = 0.22f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text("Local", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                AuroraGlassCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("DESCRIPTION", color = palette.textSecondary, fontSize = 10.sp)
                        Text(
                            text = description,
                            color = palette.textPrimary.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                    }
                }
            }

            item {
                AuroraGlassCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        TitleActionButton(
                            icon = AuroraIconKind.HEART,
                            label = if (inLibrary) "In library" else "Add to library",
                            active = inLibrary,
                        ) { inLibrary = !inLibrary }
                        TitleActionButton(AuroraIconKind.SYNC, "Tracking", false) {}
                        TitleActionButton(AuroraIconKind.DOWNLOAD, "Download", false) {}
                        TitleActionButton(AuroraIconKind.BOOK, "EPUB", false, onStartReading)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun TitleActionButton(
    icon: AuroraIconKind,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (active) palette.accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f))
                .border(1.dp, if (active) palette.accent else Color.White.copy(alpha = 0.10f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AuroraIcon(icon, if (active) palette.accent else palette.textPrimary, 18.dp)
        }
        Text(label, color = palette.textSecondary, fontSize = 11.sp)
    }
}
