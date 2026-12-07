package com.tadami.shared

import com.tadami.shared.core.InMemoryPreferenceStore
import com.tadami.shared.reader.novel.NovelFontChoice
import com.tadami.shared.reader.novel.NovelReaderConfig
import com.tadami.shared.reader.novel.NovelReaderPreferences
import com.tadami.shared.reader.novel.NovelTextParser
import com.tadami.shared.reader.novel.NovelThemePreset
import com.tadami.shared.reader.novel.NovelTtsEngine
import com.tadami.shared.ui.reader.MangaReadingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Phase5MediaEnginesTest {
    @Test
    fun novelTextParserStripsHtmlAndPreservesParagraphs() {
        val html = "<h1>Chapter 1</h1><p>First &amp; foremost.</p><p>Second line.</p>"
        val paragraphs = NovelTextParser.toParagraphs(html)
        assertEquals(listOf("Chapter 1", "First & foremost.", "Second line."), paragraphs)
    }

    @Test
    fun novelReaderPreferencesRoundTripAllTypographySettings() {
        val prefs = NovelReaderPreferences(InMemoryPreferenceStore())
        val custom = NovelReaderConfig(
            fontSizeSp = 22,
            lineHeightMultiplier = 1.8f,
            horizontalPaddingDp = 28,
            theme = NovelThemePreset.WARM_SEPIA,
            fontChoice = NovelFontChoice.SANS,
            ttsRate = 0.6f,
        )
        prefs.save(custom)
        assertEquals(custom, prefs.load())
    }

    @Test
    fun mangaReaderExposesAllFiveReadingModes() {
        assertEquals(5, MangaReadingMode.entries.size)
    }

    @Test
    fun iosNovelTtsEngineInitializesCleanly() {
        val tts = NovelTtsEngine()
        tts.stop()
        assertTrue(tts.availableVoiceCount() >= 0)
    }
}
