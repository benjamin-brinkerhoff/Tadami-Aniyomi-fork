package com.tadami.shared.achievement

import com.tadami.shared.core.PreferenceStore

enum class AchievementCategory(val key: String, val label: String) {
    NOVEL("novel", "Novel"),
    MANGA("manga", "Manga"),
    ANIME("anime", "Anime"),
    BOTH("both", "General"),
    SECRET("secret", "Secret"),
}

data class AchievementDef(
    val id: String,
    val title: String,
    val category: AchievementCategory,
    val type: String,
    val threshold: Int,
    val points: Int,
)

data class AchievementProgressState(
    val def: AchievementDef,
    val progress: Int,
    val isUnlocked: Boolean,
)

/**
 * Complete 116-achievement catalog mirroring app/src/main/assets/achievements/achievements.json.
 */
object AchievementCatalog {
    private val mangaIds = listOf(
        AchievementDef("first_chapter", "First steps", AchievementCategory.MANGA, "event", 1, 10),
        AchievementDef("read_10_chapters", "Rookie reader", AchievementCategory.MANGA, "quantity", 10, 25),
        AchievementDef("read_50_chapters", "Manga reader", AchievementCategory.MANGA, "quantity", 50, 75),
        AchievementDef("read_100_chapters", "Manga enthusiast", AchievementCategory.MANGA, "quantity", 100, 100),
        AchievementDef("read_500_chapters", "Manga fan", AchievementCategory.MANGA, "quantity", 500, 250),
        AchievementDef("read_1000_chapters", "Manga legend", AchievementCategory.MANGA, "quantity", 1000, 500),
        AchievementDef("complete_1_manga", "Finisher", AchievementCategory.MANGA, "event", 1, 25),
        AchievementDef("complete_10_manga", "Story collector", AchievementCategory.MANGA, "quantity", 10, 75),
        AchievementDef("complete_50_manga", "Finale seeker", AchievementCategory.MANGA, "quantity", 50, 200),
        AchievementDef("read_long_manga", "Long-haul reader", AchievementCategory.MANGA, "event", 1, 100),
    )

    private val novelIds = listOf(
        AchievementDef("first_novel_chapter", "First lines", AchievementCategory.NOVEL, "event", 1, 10),
        AchievementDef("read_10_novel_chapters", "Novel rookie", AchievementCategory.NOVEL, "quantity", 10, 25),
        AchievementDef("read_50_novel_chapters", "Novel reader", AchievementCategory.NOVEL, "quantity", 50, 75),
        AchievementDef("read_100_novel_chapters", "Novel enthusiast", AchievementCategory.NOVEL, "quantity", 100, 100),
        AchievementDef("read_500_novel_chapters", "Novel fan", AchievementCategory.NOVEL, "quantity", 500, 250),
        AchievementDef("read_1000_novel_chapters", "Novel legend", AchievementCategory.NOVEL, "quantity", 1000, 500),
        AchievementDef("complete_1_novel", "First novel finale", AchievementCategory.NOVEL, "event", 1, 25),
        AchievementDef("complete_10_novel", "Novel story collector", AchievementCategory.NOVEL, "quantity", 10, 75),
        AchievementDef("complete_50_novel", "Ending seeker", AchievementCategory.NOVEL, "quantity", 50, 200),
        AchievementDef("read_long_novel", "Novel marathon", AchievementCategory.NOVEL, "event", 1, 100),
        AchievementDef("save_5_quotes", "Inkwell", AchievementCategory.NOVEL, "feature_based", 5, 150),
    )

    private val animeIds = listOf(
        AchievementDef("first_episode", "First watch", AchievementCategory.ANIME, "event", 1, 10),
        AchievementDef("watch_10_episodes", "Beginner marathoner", AchievementCategory.ANIME, "quantity", 10, 25),
        AchievementDef("watch_50_episodes", "Binger", AchievementCategory.ANIME, "quantity", 50, 75),
        AchievementDef("watch_100_episodes", "Anime enthusiast", AchievementCategory.ANIME, "quantity", 100, 100),
        AchievementDef("watch_500_episodes", "Dedicated otaku", AchievementCategory.ANIME, "quantity", 500, 250),
        AchievementDef("watch_1000_episodes", "Anime legend", AchievementCategory.ANIME, "quantity", 1000, 500),
        AchievementDef("complete_1_anime", "Finalist", AchievementCategory.ANIME, "event", 1, 25),
        AchievementDef("complete_10_anime", "Story seeker", AchievementCategory.ANIME, "quantity", 10, 75),
        AchievementDef("complete_50_anime", "Season conqueror", AchievementCategory.ANIME, "quantity", 50, 200),
    )

    private val bothIds = listOf(
        AchievementDef("genre_explorer", "Genre explorer", AchievementCategory.BOTH, "diversity", 5, 150),
        AchievementDef("genre_explorer_complete", "Genre master", AchievementCategory.BOTH, "diversity", 10, 300),
        AchievementDef("genre_explorer_ultimate", "Genre deity", AchievementCategory.BOTH, "diversity", 20, 500),
        AchievementDef("week_warrior", "Week warrior", AchievementCategory.BOTH, "streak", 7, 200),
        AchievementDef("month_master", "Month master", AchievementCategory.BOTH, "streak", 30, 500),
        AchievementDef("season_champion", "Season champion", AchievementCategory.BOTH, "streak", 90, 1000),
        AchievementDef("yearly_devotee", "Yearly devotee", AchievementCategory.BOTH, "streak", 365, 2500),
        AchievementDef("library_collector", "Library collector", AchievementCategory.BOTH, "library", 100, 150),
        AchievementDef("library_hoarder", "Library keeper", AchievementCategory.BOTH, "library", 500, 400),
        AchievementDef("library_titan", "Library titan", AchievementCategory.BOTH, "library", 1000, 800),
        AchievementDef("library_god", "Library deity", AchievementCategory.BOTH, "library", 5000, 1500),
        AchievementDef("content_master", "Content master", AchievementCategory.BOTH, "quantity", 1000, 500),
        AchievementDef("content_god", "Content deity", AchievementCategory.BOTH, "quantity", 5000, 1000),
        AchievementDef("content_overlord", "Universe overlord", AchievementCategory.BOTH, "quantity", 10000, 2000),
        AchievementDef("master_achiever", "Master achiever", AchievementCategory.BOTH, "meta", 10, 500),
        AchievementDef("achievement_hunter", "Achievement hunter", AchievementCategory.BOTH, "meta", 25, 1000),
        AchievementDef("achievement_collector", "Achievement collector", AchievementCategory.BOTH, "meta", 50, 2000),
        AchievementDef("achievement_completionist", "Completionist", AchievementCategory.BOTH, "meta", 75, 5000),
        AchievementDef("balanced_fan", "Balanced fan", AchievementCategory.BOTH, "balanced", 50, 200),
        AchievementDef("hybrid_connoisseur", "Hybrid connoisseur", AchievementCategory.BOTH, "balanced", 500, 500),
        AchievementDef("perfect_balance", "Perfect balance", AchievementCategory.BOTH, "balanced", 1000, 1000),
        AchievementDef("night_owl", "Night owl", AchievementCategory.BOTH, "time_based", 1, 50),
        AchievementDef("early_bird", "Early bird", AchievementCategory.BOTH, "time_based", 1, 50),
        AchievementDef("marathon_reader", "Marathon reader", AchievementCategory.BOTH, "time_based", 1, 100),
        AchievementDef("download_starter", "Download starter", AchievementCategory.BOTH, "feature_based", 10, 25),
        AchievementDef("chapter_collector", "Chapter collector", AchievementCategory.BOTH, "feature_based", 100, 100),
        AchievementDef("trophy_hunter", "Trophy hunter", AchievementCategory.BOTH, "feature_based", 500, 300),
        AchievementDef("search_user", "Search user", AchievementCategory.BOTH, "feature_based", 25, 50),
        AchievementDef("advanced_explorer", "Advanced explorer", AchievementCategory.BOTH, "feature_based", 50, 150),
        AchievementDef("filter_master", "Filter master", AchievementCategory.BOTH, "feature_based", 20, 50),
        AchievementDef("backup_master", "Backup master", AchievementCategory.BOTH, "feature_based", 1, 100),
        AchievementDef("settings_explorer", "Settings explorer", AchievementCategory.BOTH, "feature_based", 15, 25),
        AchievementDef("stats_viewer", "Stats viewer", AchievementCategory.BOTH, "feature_based", 5, 25),
        AchievementDef("theme_changer", "Theme changer", AchievementCategory.BOTH, "feature_based", 10, 50),
        AchievementDef("trinity_initiate", "Trinity initiate", AchievementCategory.BOTH, "balanced", 25, 150),
        AchievementDef("trinity_master", "Trinity master", AchievementCategory.BOTH, "balanced", 200, 500),
        AchievementDef("trinity_legend", "Trinity legend", AchievementCategory.BOTH, "balanced", 1000, 1500),
        AchievementDef("three_realms_collector", "Three realms collector", AchievementCategory.BOTH, "library", 10, 300),
        AchievementDef("event_horizon_cartographer", "Event horizon cartographer", AchievementCategory.BOTH, "diversity", 100, 450),
        AchievementDef("the_finisher", "The finisher", AchievementCategory.BOTH, "library", 50, 250),
        AchievementDef("the_closer", "The closer", AchievementCategory.BOTH, "library", 90, 800),
        AchievementDef("romance_devotee", "Hopeless romantic", AchievementCategory.BOTH, "diversity", 15, 150),
        AchievementDef("horror_aficionado", "Night terrors", AchievementCategory.BOTH, "diversity", 15, 150),
        AchievementDef("isekai_addict", "Truck-kun survivor", AchievementCategory.BOTH, "diversity", 20, 200),
        AchievementDef("slice_of_life_zen", "Slice of zen", AchievementCategory.BOTH, "diversity", 15, 150),
        AchievementDef("reading_immersion_bronze", "Bronze immersion", AchievementCategory.BOTH, "feature_based", 60, 150),
        AchievementDef("reading_immersion_silver", "Silver immersion", AchievementCategory.BOTH, "feature_based", 120, 300),
        AchievementDef("reading_immersion_gold", "Gold immersion", AchievementCategory.BOTH, "feature_based", 300, 500),
        AchievementDef("reading_immersion_platinum", "Platinum immersion", AchievementCategory.BOTH, "feature_based", 600, 1000),
        AchievementDef("anime_novel_hybrid_bronze", "Anime-novel hybrid", AchievementCategory.BOTH, "balanced", 25, 200),
        AchievementDef("anime_novel_hybrid_silver", "Anime-novel connoisseur", AchievementCategory.BOTH, "balanced", 100, 500),
        AchievementDef("anime_novel_hybrid_gold", "Anime-novel master", AchievementCategory.BOTH, "balanced", 500, 1000),
        AchievementDef("cross_media_champion_bronze", "Cross-media beginner", AchievementCategory.BOTH, "balanced", 50, 300),
        AchievementDef("cross_media_champion_silver", "Cross-media enthusiast", AchievementCategory.BOTH, "balanced", 500, 800),
        AchievementDef("cross_media_champion_gold", "Cross-media champion", AchievementCategory.BOTH, "balanced", 2000, 1500),
        AchievementDef("rank_up_1", "Rank I: Apprentice", AchievementCategory.BOTH, "meta", 100, 0),
        AchievementDef("rank_up_2", "Rank II: Initiate", AchievementCategory.BOTH, "meta", 500, 0),
        AchievementDef("rank_up_3", "Rank III: Adept", AchievementCategory.BOTH, "meta", 1000, 0),
        AchievementDef("rank_up_4", "Rank IV: Veteran", AchievementCategory.BOTH, "meta", 2500, 0),
        AchievementDef("rank_up_5", "Rank V: Expert", AchievementCategory.BOTH, "meta", 5000, 0),
        AchievementDef("rank_up_6", "Rank VI: Master", AchievementCategory.BOTH, "meta", 10000, 0),
        AchievementDef("rank_up_7", "Rank VII: Champion", AchievementCategory.BOTH, "meta", 25000, 0),
        AchievementDef("rank_up_8", "Rank VIII: Legend", AchievementCategory.BOTH, "meta", 50000, 0),
        AchievementDef("rank_up_9", "Rank IX: Mythic", AchievementCategory.BOTH, "meta", 100000, 0),
        AchievementDef("rank_up_10", "Rank X: Transcendent", AchievementCategory.BOTH, "meta", 250000, 0),
        AchievementDef("time_paradox", "Time Paradox", AchievementCategory.BOTH, "event", 1, 150),
        AchievementDef("void_broadcast_unlocked", "Transmission Lost", AchievementCategory.BOTH, "event", 1, 999),
    )

    private val secretIds = listOf(
        AchievementDef("persistent_clicker", "Persistent clicker", AchievementCategory.SECRET, "feature_based", 10, 50),
        AchievementDef("secret_hall_unlocked", "Secret hall unlocked", AchievementCategory.SECRET, "feature_based", 1, 125),
        AchievementDef("secret_crybaby", "Crybaby", AchievementCategory.SECRET, "secret", 1, 100),
        AchievementDef("secret_harem_king", "Harem king", AchievementCategory.SECRET, "secret", 20, 150),
        AchievementDef("secret_isekai_truck", "Truck victim", AchievementCategory.SECRET, "secret", 20, 150),
        AchievementDef("secret_chad", "Chad reader", AchievementCategory.SECRET, "secret", 1, 200),
        AchievementDef("secret_shonen", "Power of friendship", AchievementCategory.SECRET, "secret", 10, 300),
        AchievementDef("secret_deku", "Plus ultra", AchievementCategory.SECRET, "secret", 1, 150),
        AchievementDef("secret_eren", "Tatakae", AchievementCategory.SECRET, "secret", 1, 200),
        AchievementDef("secret_lelouch", "All according to plan", AchievementCategory.SECRET, "secret", 1, 200),
        AchievementDef("secret_saitama", "Average enjoyer", AchievementCategory.SECRET, "secret", 1, 150),
        AchievementDef("secret_jojo", "It was me, Dio!", AchievementCategory.SECRET, "secret", 1, 200),
        AchievementDef("secret_onepiece", "King of pirates", AchievementCategory.SECRET, "secret", 1000, 500),
        AchievementDef("secret_goku", "Not even my final form!", AchievementCategory.SECRET, "secret", 9000, 500),
        AchievementDef("secret_shadow_monarch", "Arise", AchievementCategory.SECRET, "secret", 1, 250),
        AchievementDef("secret_weeb_awakening", "Weeb awakening", AchievementCategory.SECRET, "secret", 50, 200),
        AchievementDef("aurora_heart", "???", AchievementCategory.SECRET, "secret", 1, 0),
        AchievementDef("lattice_resonance", "Lattice Resonance", AchievementCategory.SECRET, "secret", 1, 0),
        AchievementDef("crystal_memorial_v1", "In Memory of Crystal", AchievementCategory.SECRET, "event", 1, 999),
    )

    val all: List<AchievementDef> = mangaIds + novelIds + animeIds + bothIds + secretIds

    fun byId(id: String): AchievementDef? = all.firstOrNull { it.id == id }
}

class AchievementTracker(
    private val store: PreferenceStore,
) {
    fun progressOf(id: String): Int = store.getInt("ach_prog_$id", 0)

    fun isUnlocked(id: String): Boolean = store.getBoolean("ach_unlocked_$id", false)

    fun increment(id: String, delta: Int = 1): AchievementDef? {
        val def = AchievementCatalog.byId(id) ?: return null
        val next = (progressOf(id) + delta).coerceAtMost(def.threshold)
        store.putInt("ach_prog_$id", next)
        if (!isUnlocked(id) && next >= def.threshold) {
            store.putBoolean("ach_unlocked_$id", true)
            return def
        }
        return null
    }

    fun unlock(id: String): AchievementDef? {
        val def = AchievementCatalog.byId(id) ?: return null
        if (isUnlocked(id)) return null
        store.putInt("ach_prog_$id", def.threshold)
        store.putBoolean("ach_unlocked_$id", true)
        return def
    }

    fun allStates(): List<AchievementProgressState> = AchievementCatalog.all.map { def ->
        AchievementProgressState(
            def = def,
            progress = progressOf(def.id),
            isUnlocked = isUnlocked(def.id),
        )
    }

    fun totalXp(): Int = allStates().filter { it.isUnlocked }.sumOf { it.def.points }

    fun unlockedCount(): Int = allStates().count { it.isUnlocked }
}
