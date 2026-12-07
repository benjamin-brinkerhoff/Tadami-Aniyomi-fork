package com.tadami.shared.backup

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

/**
 * Wire-compatible Protobuf schema mirroring Android Tadami's Backup.kt / LegacyBackup
 * so .tachibk / .proto.gz backups transfer 1:1 between Android and iOS.
 */
@Serializable
data class TadamiBackup(
    @ProtoNumber(1) val backupManga: List<BackupEntry> = emptyList(),
    @ProtoNumber(2) val backupCategories: List<BackupCategory> = emptyList(),
    @ProtoNumber(3) val backupAnime: List<BackupEntry> = emptyList(),
    @ProtoNumber(4) val backupAnimeCategories: List<BackupCategory> = emptyList(),
    @ProtoNumber(5) val backupNovel: List<BackupEntry> = emptyList(),
    @ProtoNumber(6) val backupNovelCategories: List<BackupCategory> = emptyList(),
    @ProtoNumber(101) val backupSources: List<BackupSource> = emptyList(),
    @ProtoNumber(103) val backupAnimeSources: List<BackupSource> = emptyList(),
    @ProtoNumber(104) val backupPreferences: List<BackupPreference> = emptyList(),
    @ProtoNumber(107) val backupAnimeExtensionRepo: List<BackupExtensionRepo> = emptyList(),
    @ProtoNumber(108) val backupMangaExtensionRepo: List<BackupExtensionRepo> = emptyList(),
    @ProtoNumber(110) val backupNovelExtensionRepo: List<BackupExtensionRepo> = emptyList(),
    @ProtoNumber(111) val backupNovelSources: List<BackupSource> = emptyList(),
    @ProtoNumber(600) val backupAchievements: List<BackupAchievementRecord> = emptyList(),
    @ProtoNumber(601) val backupUserProfile: BackupUserProfileRecord? = null,
    @ProtoNumber(602) val backupActivityLog: List<BackupDayActivityRecord> = emptyList(),
    @ProtoNumber(604) val backupCrystalMemorial: BackupCrystalMemorialRecord? = null,
    @ProtoNumber(650) val backupAnimeExtensionStore: List<BackupExtensionRepo> = emptyList(),
    @ProtoNumber(651) val backupMangaExtensionStore: List<BackupExtensionRepo> = emptyList(),
    @ProtoNumber(652) val backupNovelExtensionStore: List<BackupExtensionRepo> = emptyList(),
)

@Serializable
data class BackupEntry(
    @ProtoNumber(1) val source: Long = 0L,
    @ProtoNumber(2) val url: String = "",
    @ProtoNumber(3) val title: String = "",
    @ProtoNumber(4) val artist: String? = null,
    @ProtoNumber(5) val author: String? = null,
    @ProtoNumber(6) val description: String? = null,
    @ProtoNumber(7) val genre: List<String> = emptyList(),
    @ProtoNumber(8) val status: Int = 0,
    @ProtoNumber(9) val thumbnailUrl: String? = null,
    @ProtoNumber(13) val dateAdded: Long = 0L,
    @ProtoNumber(14) val viewer: Int = 0,
    @ProtoNumber(16) val chapters: List<BackupUnit> = emptyList(),
    @ProtoNumber(17) val categories: List<Long> = emptyList(),
    @ProtoNumber(18) val tracking: List<BackupTracking> = emptyList(),
    @ProtoNumber(100) val favorite: Boolean = true,
)

@Serializable
data class BackupUnit(
    @ProtoNumber(1) val url: String = "",
    @ProtoNumber(2) val name: String = "",
    @ProtoNumber(3) val scanlator: String? = null,
    @ProtoNumber(4) val read: Boolean = false,
    @ProtoNumber(5) val bookmark: Boolean = false,
    @ProtoNumber(6) val lastPageRead: Long = 0L,
    @ProtoNumber(7) val dateFetch: Long = 0L,
    @ProtoNumber(8) val dateUpload: Long = 0L,
    @ProtoNumber(9) val chapterNumber: Float = 0f,
    @ProtoNumber(10) val sourceOrder: Long = 0L,
)

@Serializable
data class BackupCategory(
    @ProtoNumber(1) val name: String = "",
    @ProtoNumber(2) val order: Long = 0L,
    @ProtoNumber(100) val flags: Long = 0L,
)

@Serializable
data class BackupSource(
    @ProtoNumber(1) val name: String = "",
    @ProtoNumber(2) val sourceId: Long = 0L,
)

@Serializable
data class BackupPreference(
    @ProtoNumber(1) val key: String = "",
    @ProtoNumber(2) val value: String = "",
)

@Serializable
data class BackupExtensionRepo(
    @ProtoNumber(1) val baseUrl: String = "",
    @ProtoNumber(2) val name: String = "",
    @ProtoNumber(3) val shortName: String? = null,
    @ProtoNumber(4) val website: String = "",
    @ProtoNumber(5) val signingKeyFingerprint: String = "",
)

@Serializable
data class BackupTracking(
    @ProtoNumber(1) val syncId: Int = 0,
    @ProtoNumber(2) val libraryId: Long = 0L,
    @ProtoNumber(3) val mediaIdInt: Int = 0,
    @ProtoNumber(4) val trackingUrl: String = "",
    @ProtoNumber(5) val title: String = "",
    @ProtoNumber(6) val lastChapterRead: Float = 0f,
    @ProtoNumber(7) val totalChapters: Int = 0,
    @ProtoNumber(8) val score: Float = 0f,
    @ProtoNumber(9) val status: Int = 0,
    @ProtoNumber(10) val startedReadingDate: Long = 0L,
    @ProtoNumber(11) val finishedReadingDate: Long = 0L,
    @ProtoNumber(100) val mediaId: Long = 0L,
)

@Serializable
data class BackupAchievementRecord(
    @ProtoNumber(1) val id: String = "",
    @ProtoNumber(2) val progress: Int = 0,
    @ProtoNumber(3) val maxProgress: Int = 1,
    @ProtoNumber(4) val isUnlocked: Boolean = false,
    @ProtoNumber(5) val unlockedAt: Long? = null,
)

@Serializable
data class BackupUserProfileRecord(
    @ProtoNumber(1) val totalXp: Int = 0,
    @ProtoNumber(2) val level: Int = 1,
    @ProtoNumber(3) val currentStreak: Int = 0,
    @ProtoNumber(4) val longestStreak: Int = 0,
)

@Serializable
data class BackupDayActivityRecord(
    @ProtoNumber(1) val date: String = "",
    @ProtoNumber(2) val chaptersRead: Int = 0,
    @ProtoNumber(3) val episodesWatched: Int = 0,
    @ProtoNumber(4) val novelChaptersRead: Int = 0,
)

@Serializable
data class BackupCrystalMemorialRecord(
    @ProtoNumber(1) val stage: Int = 0,
    @ProtoNumber(2) val unlockedAt: Long? = null,
)
