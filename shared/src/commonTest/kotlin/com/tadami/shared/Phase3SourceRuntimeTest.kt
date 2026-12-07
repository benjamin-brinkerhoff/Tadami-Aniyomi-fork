package com.tadami.shared

import com.tadami.shared.source.hybrid.SuwayomiBridgeConfig
import com.tadami.shared.source.js.LnReaderPluginRuntime
import com.tadami.shared.source.local.LocalMediaKind
import com.tadami.shared.source.local.LocalSourceCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Phase3SourceRuntimeTest {
    @Test
    fun localSourceCatalogClassifiesAllMediaFormats() {
        assertEquals(LocalMediaKind.NOVEL, LocalSourceCatalog.classifyExtension("LordOfTheMysteries.epub"))
        assertEquals(LocalMediaKind.NOVEL, LocalSourceCatalog.classifyExtension("chapter01.fb2"))
        assertEquals(LocalMediaKind.MANGA, LocalSourceCatalog.classifyExtension("vol01.cbz"))
        assertEquals(LocalMediaKind.ANIME, LocalSourceCatalog.classifyExtension("ep01.mkv"))
    }

    @Test
    fun lnReaderManifestIndexParsesStandardRepoJson() {
        val runtime = LnReaderPluginRuntime()
        val indexJson = """
            [
              {
                "id": "novelfire",
                "name": "NovelFire",
                "site": "https://novelfire.net",
                "lang": "English",
                "version": "1.0.5",
                "url": "https://example.com/plugins/novelfire.js"
              }
            ]
        """.trimIndent()

        val manifests = runtime.parseIndexJson(indexJson)
        assertEquals(1, manifests.size)
        assertEquals("novelfire", manifests.first().id)
        assertEquals("NovelFire", manifests.first().name)
        runtime.close()
    }

    @Test
    fun lnReaderPluginExecutesNativelyOnIosJavaScriptCore() {
        if (!getPlatform().isIos) return

        val runtime = LnReaderPluginRuntime()
        runtime.loadPlugin(
            """
            module.exports = {
                popularNovels: function(page) {
                    return [{ name: "Shadow Slave", path: "/shadow-slave", cover: "https://img/ss.jpg" }];
                },
                searchNovels: function(q, page) {
                    return [{ name: "Found: " + q, path: "/search/1" }];
                },
                parseChapter: function(path) {
                    return "<p>Chapter content for " + path + "</p>";
                }
            };
            """.trimIndent(),
        )

        val popular = runtime.popularNovels(1)
        assertEquals(1, popular.size)
        assertEquals("Shadow Slave", popular.first().name)

        val searched = runtime.searchNovels("Aurora", 1)
        assertEquals("Found: Aurora", searched.first().name)

        val html = runtime.parseChapterHtml("/ch-1")
        assertTrue(html.contains("Chapter content for /ch-1"))
        runtime.close()
    }

    @Test
    fun suwayomiBridgeNormalizesTrailingSlash() {
        val cfg = SuwayomiBridgeConfig(baseUrl = "http://192.168.1.50:4567/")
        assertEquals("http://192.168.1.50:4567", cfg.normalizedBaseUrl)
    }
}
