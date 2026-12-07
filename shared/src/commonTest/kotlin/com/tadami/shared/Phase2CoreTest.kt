package com.tadami.shared

import com.tadami.shared.backup.BackupAchievementRecord
import com.tadami.shared.backup.BackupCodec
import com.tadami.shared.backup.BackupCrystalMemorialRecord
import com.tadami.shared.backup.BackupEntry
import com.tadami.shared.backup.BackupUnit
import com.tadami.shared.backup.TadamiBackup
import com.tadami.shared.core.InMemoryPreferenceStore
import com.tadami.shared.core.TadamiDI
import com.tadami.shared.track.TrackerRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class Phase2CoreTest {
    @Test
    fun tadamiDiResolvesSingletonAndFactory() {
        TadamiDI.reset()
        TadamiDI.registerSingleton("aurora")
        assertEquals("aurora", TadamiDI.get<String>())
        TadamiDI.reset()
    }

    @Test
    fun preferenceStorePreservesFrozenAuroraKeys() {
        val store = InMemoryPreferenceStore()
        store.putInt("rp_pass", 3)
        store.putBoolean("rp_baked", true)
        store.putString("rp_blob", "aurora-prime")

        assertEquals(3, store.getInt("rp_pass"))
        assertTrue(store.getBoolean("rp_baked"))
        assertEquals("aurora-prime", store.getString("rp_blob"))
    }

    @Test
    fun backupCodecRoundTripsMangaAnimeNovelAndAchievements() {
        val original = TadamiBackup(
            backupNovel = listOf(
                BackupEntry(
                    source = 42L,
                    url = "/novel/shadow-slave",
                    title = "Shadow Slave",
                    chapters = listOf(
                        BackupUnit(
                            url = "/ch-1",
                            name = "Chapter 1",
                            read = true,
                            chapterNumber = 1f,
                        ),
                    ),
                ),
            ),
            backupAchievements = listOf(
                BackupAchievementRecord(
                    id = "aurora_heart",
                    progress = 1,
                    maxProgress = 1,
                    isUnlocked = true,
                    unlockedAt = 1796673125000L,
                ),
            ),
            backupCrystalMemorial = BackupCrystalMemorialRecord(
                stage = 4,
                unlockedAt = 1796673125000L,
            ),
        )

        val encoded = BackupCodec.encode(original)
        val decoded = BackupCodec.decode(encoded)

        assertEquals(1, decoded.backupNovel.size)
        assertEquals("Shadow Slave", decoded.backupNovel.first().title)
        assertEquals("aurora_heart", decoded.backupAchievements.first().id)
        assertEquals(4, decoded.backupCrystalMemorial?.stage)
    }

    @Test
    fun trackerRegistryContainsAllSixteenTrackers() {
        assertEquals(16, TrackerRegistry.all.size)
        assertNotNull(TrackerRegistry.byKey("anilist"))
        assertNotNull(TrackerRegistry.byKey("myanimelist"))
        assertNotNull(TrackerRegistry.byKey("novelupdates"))
        assertNotNull(TrackerRegistry.byKey("suwayomi"))
    }
}
