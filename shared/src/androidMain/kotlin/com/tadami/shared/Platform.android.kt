package com.tadami.shared

import android.os.Build

private class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
    override val isIos: Boolean = false
}

actual fun getPlatform(): Platform = AndroidPlatform()
