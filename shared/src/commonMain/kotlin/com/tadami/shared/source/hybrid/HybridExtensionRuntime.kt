package com.tadami.shared.source.hybrid

import com.tadami.shared.network.TadamiJson
import com.tadami.shared.source.js.JsRuntimeEngine
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.serialization.Serializable

enum class HybridSourceBackend {
    ON_DEVICE_JS,
    SUWAYOMI_BRIDGE,
}

@Serializable
data class HybridMediaItem(
    val id: String,
    val title: String,
    val url: String,
    val thumbnailUrl: String? = null,
)

data class SuwayomiBridgeConfig(
    val baseUrl: String,
    val authHeader: String? = null,
) {
    val normalizedBaseUrl: String
        get() = baseUrl.trimEnd('/')
}

/**
 * Option 1 Hybrid Manga/Anime extension runtime:
 * 1) On-device JavaScriptCore runner for standalone JS manga/anime sources.
 * 2) Built-in Suwayomi / Tadami-Bridge client for full Android .apk extension repo parity.
 */
class JsMediaSourceAdapter(
    private val engine: JsRuntimeEngine = JsRuntimeEngine(),
) {
    val backend: HybridSourceBackend = HybridSourceBackend.ON_DEVICE_JS

    fun loadSource(sourceJs: String) {
        engine.evaluateToString(
            """
            var exports = {};
            var module = { exports: exports };
            $sourceJs
            var __tadamiMediaSource = (module.exports && module.exports.default)
                ? module.exports.default
                : module.exports;
            """.trimIndent(),
        )
    }

    fun search(query: String, page: Int = 1): List<HybridMediaItem> {
        val escaped = query.replace("\\", "\\\\").replace("\"", "\\\"")
        val raw = engine.evaluateToString(
            "JSON.stringify(__tadamiMediaSource.search(\"$escaped\", $page) || [])",
        ) ?: return emptyList()
        return TadamiJson.decodeFromString(raw)
    }

    fun close() = engine.close()
}

class SuwayomiBridgeClient(
    private val httpClient: HttpClient,
    private val config: SuwayomiBridgeConfig,
) {
    val backend: HybridSourceBackend = HybridSourceBackend.SUWAYOMI_BRIDGE

    fun sourcesEndpoint(): String = "${config.normalizedBaseUrl}/api/v1/source/list"

    suspend fun fetchSourcesJson(): String = httpClient.get(sourcesEndpoint()) {
        config.authHeader?.let { header(HttpHeaders.Authorization, it) }
    }.bodyAsText()
}
