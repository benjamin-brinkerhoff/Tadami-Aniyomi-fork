package com.tadami.shared.ui

import com.tadami.shared.core.PreferenceStore

enum class AuroraAppTheme {
    AURORA,
    AURORA_PRIME,
    AMOLED,
    E_INK,
}

data class AuroraUiConfig(
    val theme: AuroraAppTheme = AuroraAppTheme.AURORA,
    val darkAmoled: Boolean = false,
    val showNovelSection: Boolean = true,
    val showMangaSection: Boolean = true,
    val showAnimeSection: Boolean = true,
    val libraryImmersiveMode: Boolean = false,
    val librarySwipeCategories: Boolean = true,
    val animatedAuroraBackground: Boolean = true,
    val darkRimLightEnabled: Boolean = true,
    val finishedStampEnabled: Boolean = true,
    val disableHomeHeaderScrollHide: Boolean = false,
    val showCelestialNavbar: Boolean = false,
    val showCircuitNavbar: Boolean = false,
)

/**
 * Persists all Aurora UI customization toggles using the exact Android UiPreferences.kt keys.
 */
class AuroraUiPreferences(
    private val store: PreferenceStore,
) {
    fun load(): AuroraUiConfig {
        val themeName = store.getString(KEY_APP_THEME, AuroraAppTheme.AURORA.name)
        val theme = AuroraAppTheme.entries.firstOrNull { it.name == themeName } ?: AuroraAppTheme.AURORA
        return AuroraUiConfig(
            theme = theme,
            darkAmoled = store.getBoolean(KEY_DARK_AMOLED, false),
            showNovelSection = store.getBoolean(KEY_SHOW_NOVEL, true),
            showMangaSection = store.getBoolean(KEY_SHOW_MANGA, true),
            showAnimeSection = store.getBoolean(KEY_SHOW_ANIME, true),
            libraryImmersiveMode = store.getBoolean(KEY_LIBRARY_IMMERSIVE, false),
            librarySwipeCategories = store.getBoolean(KEY_LIBRARY_SWIPE, true),
            animatedAuroraBackground = store.getBoolean(KEY_ANIMATED_BG, true),
            darkRimLightEnabled = store.getBoolean(KEY_DARK_RIM_LIGHT, true),
            finishedStampEnabled = store.getBoolean(KEY_FINISHED_STAMP, true),
            disableHomeHeaderScrollHide = store.getBoolean(KEY_DISABLE_HEADER_HIDE, false),
            showCelestialNavbar = store.getBoolean(KEY_CELESTIAL_NAVBAR, false),
            showCircuitNavbar = store.getBoolean(KEY_CIRCUIT_NAVBAR, false),
        )
    }

    fun save(config: AuroraUiConfig) {
        store.putString(KEY_APP_THEME, config.theme.name)
        store.putBoolean(KEY_DARK_AMOLED, config.darkAmoled)
        store.putBoolean(KEY_SHOW_NOVEL, config.showNovelSection)
        store.putBoolean(KEY_SHOW_MANGA, config.showMangaSection)
        store.putBoolean(KEY_SHOW_ANIME, config.showAnimeSection)
        store.putBoolean(KEY_LIBRARY_IMMERSIVE, config.libraryImmersiveMode)
        store.putBoolean(KEY_LIBRARY_SWIPE, config.librarySwipeCategories)
        store.putBoolean(KEY_ANIMATED_BG, config.animatedAuroraBackground)
        store.putBoolean(KEY_DARK_RIM_LIGHT, config.darkRimLightEnabled)
        store.putBoolean(KEY_FINISHED_STAMP, config.finishedStampEnabled)
        store.putBoolean(KEY_DISABLE_HEADER_HIDE, config.disableHomeHeaderScrollHide)
        store.putBoolean(KEY_CELESTIAL_NAVBAR, config.showCelestialNavbar)
        store.putBoolean(KEY_CIRCUIT_NAVBAR, config.showCircuitNavbar)
    }

    companion object {
        const val KEY_APP_THEME = "pref_app_theme"
        const val KEY_DARK_AMOLED = "pref_theme_dark_amoled_key"
        const val KEY_SHOW_ANIME = "aurora_show_anime_section"
        const val KEY_SHOW_MANGA = "aurora_show_manga_section"
        const val KEY_SHOW_NOVEL = "aurora_show_novel_section"
        const val KEY_LIBRARY_IMMERSIVE = "aurora_library_immersive_mode"
        const val KEY_LIBRARY_SWIPE = "aurora_library_swipe_switches_categories"
        const val KEY_ANIMATED_BG = "animated_aurora_background"
        const val KEY_DARK_RIM_LIGHT = "aurora_dark_rim_light_enabled"
        const val KEY_FINISHED_STAMP = "aurora_finished_stamp_enabled"
        const val KEY_DISABLE_HEADER_HIDE = "disable_home_header_scroll_hide"
        const val KEY_CELESTIAL_NAVBAR = "show_celestial_navbar"
        const val KEY_CIRCUIT_NAVBAR = "show_circuit_navbar"
    }
}
