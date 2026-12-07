package com.tadami.shared

interface Platform {
    val name: String
    val isIos: Boolean
}

expect fun getPlatform(): Platform
