package com.tadami.shared.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

actual fun createTadamiHttpClient(): HttpClient = HttpClient(OkHttp) {
    configureTadamiDefaults()
}
