package com.tadami.shared.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
actual fun NativeVideoSurface(
    url: String,
    isPlaying: Boolean,
    playbackRate: Float,
    modifier: Modifier,
) {
    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Android MPV / Media3 Surface",
            color = Color.White,
        )
    }
}
