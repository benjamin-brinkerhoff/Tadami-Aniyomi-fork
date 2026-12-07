package com.tadami.shared.easteregg

import com.tadami.shared.core.PreferenceStore

/**
 * Frozen preference keys mirroring AuroraPrefKeys.kt byte-for-byte.
 */
object AuroraPrefKeys {
    const val STORE = "render_pipeline_cache"
    const val HINT = "rp_warm"
    const val STAGE = "rp_pass"
    const val RIDDLE = "rp_shader"
    const val DONE = "rp_baked"
    const val PAYLOAD = "rp_blob"
    const val ECHOES = "rp_trace"
    const val VER = "rp_rev"
    const val NIGHT = "rp_frames"
    const val WHISPER = "rp_hdr"
    const val SHOWN = "rp_shown"
    const val LAST_NIGHT = "rp_lamp"
    const val PENDING = "rp_pend"
}

enum class AboutEasterEggPhase {
    Idle,
    Primed,
    GlyphRain,
    PageMaterializing,
    PrologueVisible,
    Dismissing,
}

/**
 * Exact state machine mirrored from AboutEasterEggStateMachine.kt.
 */
class AboutEasterEggStateMachine(
    private val requiredPrimarySignals: Int = 7,
    private val primedWindowMs: Long = 5_000L,
    private val tapStreakWindowMs: Long = 1_500L,
) {
    var phase: AboutEasterEggPhase = AboutEasterEggPhase.Idle
        private set

    private var primedUntilMs: Long = Long.MIN_VALUE
    private var logoTapCount: Int = 0
    private var lastLogoTapAtMs: Long = Long.MIN_VALUE

    fun onPrimarySignal(nowMs: Long): AboutEasterEggPhase {
        if (phase != AboutEasterEggPhase.Idle) return phase
        logoTapCount = if (nowMs - lastLogoTapAtMs <= tapStreakWindowMs) logoTapCount + 1 else 1
        lastLogoTapAtMs = nowMs
        if (logoTapCount >= requiredPrimarySignals) {
            phase = AboutEasterEggPhase.Primed
            primedUntilMs = nowMs + primedWindowMs
        }
        return phase
    }

    fun onSecondarySignal(nowMs: Long): Boolean {
        if (phase != AboutEasterEggPhase.Primed || nowMs > primedUntilMs) return false
        phase = AboutEasterEggPhase.GlyphRain
        return true
    }

    fun advanceToPrologue() {
        phase = AboutEasterEggPhase.PrologueVisible
    }

    fun dismiss() {
        phase = AboutEasterEggPhase.Idle
        logoTapCount = 0
        primedUntilMs = Long.MIN_VALUE
    }
}

object SecretHallMatcher {
    private val triggers = setOf("secret hall", "hall of fame", "tadami hall", "aurora hall")

    fun isSecretHallQuery(query: String?): Boolean {
        val normalized = query?.trim()?.lowercase().orEmpty()
        return normalized in triggers
    }
}

enum class LatticeCarrier(val id: Int) {
    ANIME(1),
    MANGA(2),
    NOVEL(3),
}

class LatticeProtocolState(
    private val store: PreferenceStore,
) {
    fun isSynthesisDone(): Boolean = store.getBoolean(KEY_SYNTH_DONE, false)

    fun latchCarrier(carrier: LatticeCarrier) {
        store.putBoolean("lp_c_${carrier.id}", true)
        if (LatticeCarrier.entries.all { store.getBoolean("lp_c_${it.id}", false) }) {
            store.putBoolean(KEY_SYNTH_DONE, true)
        }
    }

    fun latchedCount(): Int = LatticeCarrier.entries.count { store.getBoolean("lp_c_${it.id}", false) }

    companion object {
        const val STORE = "render_pipeline"
        const val KEY_SYNTH_DONE = "lp_synth_done"
    }
}
