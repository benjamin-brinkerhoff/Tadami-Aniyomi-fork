package com.tadami.shared

import com.tadami.shared.achievement.AchievementCatalog
import com.tadami.shared.achievement.AchievementTracker
import com.tadami.shared.core.InMemoryPreferenceStore
import com.tadami.shared.easteregg.AboutEasterEggPhase
import com.tadami.shared.easteregg.AboutEasterEggStateMachine
import com.tadami.shared.easteregg.AuroraPrefKeys
import com.tadami.shared.easteregg.LatticeCarrier
import com.tadami.shared.easteregg.LatticeProtocolState
import com.tadami.shared.easteregg.SecretHallMatcher
import com.tadami.shared.ui.AuroraAppTheme
import com.tadami.shared.ui.AuroraUiConfig
import com.tadami.shared.ui.AuroraUiPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class Phase4ParityTest {
    @Test
    fun achievementCatalogHasExact116Definitions() {
        assertEquals(116, AchievementCatalog.all.size)
        assertNotNull(AchievementCatalog.byId("aurora_heart"))
        assertNotNull(AchievementCatalog.byId("lattice_resonance"))
        assertNotNull(AchievementCatalog.byId("crystal_memorial_v1"))
        assertNotNull(AchievementCatalog.byId("void_broadcast_unlocked"))
        assertNotNull(AchievementCatalog.byId("time_paradox"))
        assertNotNull(AchievementCatalog.byId("save_5_quotes"))
    }

    @Test
    fun achievementTrackerUnlocksAndAccumulatesXp() {
        val tracker = AchievementTracker(InMemoryPreferenceStore())
        val unlocked = tracker.increment("first_novel_chapter")
        assertNotNull(unlocked)
        assertEquals(10, tracker.totalXp())
        assertEquals(1, tracker.unlockedCount())
    }

    @Test
    fun aboutEasterEggStateMachineTransitionsCleanly() {
        val sm = AboutEasterEggStateMachine(requiredPrimarySignals = 7)
        for (i in 1..6) {
            assertEquals(AboutEasterEggPhase.Idle, sm.onPrimarySignal(i * 100L))
        }
        assertEquals(AboutEasterEggPhase.Primed, sm.onPrimarySignal(700L))
        assertTrue(sm.onSecondarySignal(900L))
        assertEquals(AboutEasterEggPhase.GlyphRain, sm.phase)
    }

    @Test
    fun frozenAuroraKeysAndLatticeAndSecretHallMatchSpec() {
        assertEquals("render_pipeline_cache", AuroraPrefKeys.STORE)
        assertEquals("rp_baked", AuroraPrefKeys.DONE)
        assertTrue(SecretHallMatcher.isSecretHallQuery("secret hall"))

        val lattice = LatticeProtocolState(InMemoryPreferenceStore())
        LatticeCarrier.entries.forEach { lattice.latchCarrier(it) }
        assertTrue(lattice.isSynthesisDone())
        assertEquals(3, lattice.latchedCount())
    }

    @Test
    fun auroraUiPreferencesPersistAllToggles() {
        val prefs = AuroraUiPreferences(InMemoryPreferenceStore())
        val custom = AuroraUiConfig(
            theme = AuroraAppTheme.AURORA_PRIME,
            showCelestialNavbar = true,
            showCircuitNavbar = true,
            animatedAuroraBackground = false,
        )
        prefs.save(custom)
        assertEquals(custom, prefs.load())
    }
}
