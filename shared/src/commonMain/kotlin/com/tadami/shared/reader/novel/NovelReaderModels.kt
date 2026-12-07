package com.tadami.shared.reader.novel

import com.tadami.shared.core.PreferenceStore

enum class NovelThemePreset(
    val label: String,
    val bgHex: Long,
    val textHex: Long,
) {
    AURORA_NIGHT("Aurora Night", 0xFF0F1116, 0xFFE2E8F0),
    OLED_BLACK("OLED Black", 0xFF000000, 0xFFD4D4D8),
    WARM_SEPIA("Warm Sepia", 0xFFF4ECD8, 0xFF3E2F1C),
    PARCHMENT("Parchment", 0xFFEBE0C5, 0xFF2B2118),
    PAPER_LIGHT("Paper", 0xFFFAFAFA, 0xFF18181B),
}

enum class NovelFontChoice(val label: String) {
    SERIF("Serif"),
    SANS("Sans"),
    MONO("Mono"),
}

data class NovelReaderConfig(
    val fontSizeSp: Int = 18,
    val lineHeightMultiplier: Float = 1.6f,
    val horizontalPaddingDp: Int = 20,
    val theme: NovelThemePreset = NovelThemePreset.AURORA_NIGHT,
    val fontChoice: NovelFontChoice = NovelFontChoice.SERIF,
    val ttsRate: Float = 0.5f,
)

class NovelReaderPreferences(
    private val store: PreferenceStore,
) {
    fun load(): NovelReaderConfig {
        val themeName = store.getString("novel_reader_theme", NovelThemePreset.AURORA_NIGHT.name)
        val fontName = store.getString("novel_reader_font", NovelFontChoice.SERIF.name)
        return NovelReaderConfig(
            fontSizeSp = store.getInt("novel_reader_font_size", 18).coerceIn(13, 30),
            lineHeightMultiplier = (store.getInt("novel_reader_line_height_x10", 16) / 10f).coerceIn(1.2f, 2.2f),
            horizontalPaddingDp = store.getInt("novel_reader_margin_dp", 20).coerceIn(8, 44),
            theme = NovelThemePreset.entries.firstOrNull { it.name == themeName } ?: NovelThemePreset.AURORA_NIGHT,
            fontChoice = NovelFontChoice.entries.firstOrNull { it.name == fontName } ?: NovelFontChoice.SERIF,
            ttsRate = (store.getInt("novel_tts_rate_x100", 50) / 100f).coerceIn(0.25f, 0.75f),
        )
    }

    fun save(config: NovelReaderConfig) {
        store.putInt("novel_reader_font_size", config.fontSizeSp)
        store.putInt("novel_reader_line_height_x10", (config.lineHeightMultiplier * 10f).toInt())
        store.putInt("novel_reader_margin_dp", config.horizontalPaddingDp)
        store.putString("novel_reader_theme", config.theme.name)
        store.putString("novel_reader_font", config.fontChoice.name)
        store.putInt("novel_tts_rate_x100", (config.ttsRate * 100f).toInt())
    }
}

object NovelTextParser {
    private val tagRegex = Regex("<[^>]+>")

    fun toParagraphs(rawContent: String): List<String> {
        val normalized = rawContent
            .replace("\r\n", "\n")
            .replace(Regex("</(p|div|h1|h2|h3|br|section|v)>", RegexOption.IGNORE_CASE), "\n\n")
            .replace(tagRegex, "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
        return normalized
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
}
