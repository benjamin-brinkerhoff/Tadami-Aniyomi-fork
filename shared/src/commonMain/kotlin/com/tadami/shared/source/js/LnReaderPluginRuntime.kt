package com.tadami.shared.source.js

import com.tadami.shared.network.TadamiJson
import kotlinx.serialization.Serializable

@Serializable
data class LnReaderPluginManifest(
    val id: String,
    val name: String,
    val site: String = "",
    val lang: String = "English",
    val version: String = "1.0.0",
    val url: String = "",
    val iconUrl: String = "",
)

@Serializable
data class LnReaderNovelItem(
    val name: String,
    val path: String,
    val cover: String? = null,
)

/**
 * Native iOS LNReader JS plugin runtime powered by JavaScriptCore.
 * Parses standard LNReader plugins.min.json indexes and executes JS source methods.
 */
class LnReaderPluginRuntime(
    private val engine: JsRuntimeEngine = JsRuntimeEngine(),
) {
    fun parseIndexJson(jsonText: String): List<LnReaderPluginManifest> =
        TadamiJson.decodeFromString(jsonText)

    fun loadPlugin(pluginJsSource: String) {
        val bootstrap = """
            var exports = {};
            var module = { exports: exports };
            var NovelStatus = {
                Unknown: 'Unknown',
                Ongoing: 'Ongoing',
                Completed: 'Completed',
                Licensed: 'Licensed',
                PublishingFinished: 'Publishing Finished',
                Cancelled: 'Cancelled',
                OnHiatus: 'On Hiatus'
            };
            $pluginJsSource
            var __tadamiPlugin = (module.exports && module.exports.default) ? module.exports.default : module.exports;
        """.trimIndent()
        engine.evaluateToString(bootstrap)
    }

    fun popularNovels(pageNo: Int = 1): List<LnReaderNovelItem> {
        val raw = engine.evaluateToString(
            "JSON.stringify(__tadamiPlugin.popularNovels($pageNo, {}) || [])",
        ) ?: return emptyList()
        return TadamiJson.decodeFromString(raw)
    }

    fun searchNovels(query: String, pageNo: Int = 1): List<LnReaderNovelItem> {
        val escaped = query.replace("\\", "\\\\").replace("\"", "\\\"")
        val raw = engine.evaluateToString(
            "JSON.stringify(__tadamiPlugin.searchNovels(\"$escaped\", $pageNo) || [])",
        ) ?: return emptyList()
        return TadamiJson.decodeFromString(raw)
    }

    fun parseChapterHtml(chapterPath: String): String {
        val escaped = chapterPath.replace("\\", "\\\\").replace("\"", "\\\"")
        return engine.evaluateToString(
            "String(__tadamiPlugin.parseChapter(\"$escaped\") || '')",
        ).orEmpty()
    }

    fun close() = engine.close()
}
