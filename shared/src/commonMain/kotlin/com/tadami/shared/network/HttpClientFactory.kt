package com.tadami.shared.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

val TadamiJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

internal fun HttpClientConfig<*>.configureTadamiDefaults() {
    install(ContentNegotiation) {
        json(TadamiJson)
    }
}

expect fun createTadamiHttpClient(): HttpClient
