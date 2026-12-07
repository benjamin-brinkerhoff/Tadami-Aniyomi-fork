package com.tadami.shared.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

actual fun createTadamiHttpClient(): HttpClient = HttpClient(Darwin) {
    configureTadamiDefaults()
}
