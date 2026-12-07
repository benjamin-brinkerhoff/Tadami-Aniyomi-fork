package com.tadami.shared.core

/**
 * Multiplatform preference store preserving exact Android SharedPreferences store names
 * (including frozen Easter egg stores: "render_pipeline_cache" and "render_pipeline").
 */
interface PreferenceStore {
    fun getString(key: String, defaultValue: String = ""): String
    fun putString(key: String, value: String)

    fun getInt(key: String, defaultValue: Int = 0): Int
    fun putInt(key: String, value: Int)

    fun getLong(key: String, defaultValue: Long = 0L): Long
    fun putLong(key: String, value: Long)

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean
    fun putBoolean(key: String, value: Boolean)

    fun getStringSet(key: String, defaultValue: Set<String> = emptySet()): Set<String>
    fun putStringSet(key: String, value: Set<String>)

    fun remove(key: String)
    fun contains(key: String): Boolean
}

class InMemoryPreferenceStore : PreferenceStore {
    private val map = mutableMapOf<String, Any>()

    override fun getString(key: String, defaultValue: String): String = map[key] as? String ?: defaultValue
    override fun putString(key: String, value: String) {
        map[key] = value
    }

    override fun getInt(key: String, defaultValue: Int): Int = map[key] as? Int ?: defaultValue
    override fun putInt(key: String, value: Int) {
        map[key] = value
    }

    override fun getLong(key: String, defaultValue: Long): Long = map[key] as? Long ?: defaultValue
    override fun putLong(key: String, value: Long) {
        map[key] = value
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = map[key] as? Boolean ?: defaultValue
    override fun putBoolean(key: String, value: Boolean) {
        map[key] = value
    }

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defaultValue: Set<String>): Set<String> =
        (map[key] as? Set<String>) ?: defaultValue

    override fun putStringSet(key: String, value: Set<String>) {
        map[key] = value.toSet()
    }

    override fun remove(key: String) {
        map.remove(key)
    }

    override fun contains(key: String): Boolean = map.containsKey(key)
}

expect fun createPlatformPreferenceStore(storeName: String = "tadami_prefs"): PreferenceStore
