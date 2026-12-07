package com.tadami.shared.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun NativeVideoSurface(
    url: String,
    isPlaying: Boolean,
    playbackRate: Float,
    modifier: Modifier = Modifier,
)
