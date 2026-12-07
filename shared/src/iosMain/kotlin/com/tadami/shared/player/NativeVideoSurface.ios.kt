package com.tadami.shared.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFoundation.AVLayerVideoGravityResizeAspect
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerLayer
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.Foundation.NSURL
import platform.UIKit.UIColor
import platform.UIKit.UIView

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun NativeVideoSurface(
    url: String,
    isPlaying: Boolean,
    playbackRate: Float,
    modifier: Modifier,
) {
    val player = remember(url) {
        val nsUrl = if (url.startsWith("/")) {
            NSURL.fileURLWithPath(url)
        } else {
            NSURL.URLWithString(url)
        }
        if (nsUrl != null) AVPlayer(uRL = nsUrl) else AVPlayer()
    }

    DisposableEffect(player) {
        onDispose {
            player.pause()
        }
    }

    UIKitView(
        factory = {
            val container = UIView().apply {
                backgroundColor = UIColor.blackColor
            }
            val layer = AVPlayerLayer.playerLayerWithPlayer(player).apply {
                videoGravity = AVLayerVideoGravityResizeAspect
                frame = container.bounds
            }
            container.layer.addSublayer(layer)
            container
        },
        update = { view ->
            val sublayer = view.layer.sublayers?.firstOrNull() as? AVPlayerLayer
            sublayer?.frame = view.bounds
            if (isPlaying) {
                player.play()
                player.rate = playbackRate
            } else {
                player.pause()
            }
        },
        modifier = modifier,
    )
}
