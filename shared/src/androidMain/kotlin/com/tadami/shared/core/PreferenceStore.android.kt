package com.tadami.shared.core

actual fun createPlatformPreferenceStore(storeName: String): PreferenceStore {
    // Android :app injects its Context-backed SharedPreferences implementation via TadamiDI.
    return TadamiDI.getOrNull<PreferenceStore>() ?: InMemoryPreferenceStore()
}
