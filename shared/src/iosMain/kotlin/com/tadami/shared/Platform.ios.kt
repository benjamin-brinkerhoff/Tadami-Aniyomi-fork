package com.tadami.shared

import platform.UIKit.UIDevice

private class IosPlatform : Platform {
    override val name: String = "${UIDevice.currentDevice.systemName()} ${UIDevice.currentDevice.systemVersion}"
    override val isIos: Boolean = true
}

actual fun getPlatform(): Platform = IosPlatform()
