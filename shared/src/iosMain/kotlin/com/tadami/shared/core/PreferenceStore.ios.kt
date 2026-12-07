package com.tadami.shared.core

import platform.Foundation.NSUserDefaults

private class IosPreferenceStore(
    private val defaults: NSUserDefaults,
    private val prefix: String,
) : PreferenceStore {
    private fun namespaced(key: String): String = "$prefix::$key"

    override fun getString(key: String, defaultValue: String): String =
        defaults.stringForKey(namespaced(key)) ?: defaultValue

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = namespaced(key))
    }

    override fun getInt(key: String, defaultValue: Int): Int {
        val k = namespaced(key)
        return if (defaults.objectForKey(k) != null) defaults.integerForKey(k).toInt() else defaultValue
    }

    override fun putInt(key: String, value: Int) {
        defaults.setInteger(value.toLong(), forKey = namespaced(key))
    }

    override fun getLong(key: String, defaultValue: Long): Long {
        val k = namespaced(key)
        return if (defaults.objectForKey(k) != null) defaults.integerForKey(k) else defaultValue
    }

    override fun putLong(key: String, value: Long) {
        defaults.setInteger(value, forKey = namespaced(key))
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        val k = namespaced(key)
        return if (defaults.objectForKey(k) != null) defaults.boolForKey(k) else defaultValue
    }

    override fun putBoolean(key: String, value: Boolean) {
        defaults.setBool(value, forKey = namespaced(key))
    }

    override fun getStringSet(key: String, defaultValue: Set<String>): Set<String> {
        val raw = defaults.arrayForKey(namespaced(key)) ?: return defaultValue
        return raw.mapNotNull { it as? String }.toSet()
    }

    override fun putStringSet(key: String, value: Set<String>) {
        defaults.setObject(value.toList(), forKey = namespaced(key))
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(namespaced(key))
    }

    override fun contains(key: String): Boolean = defaults.objectForKey(namespaced(key)) != null
}

actual fun createPlatformPreferenceStore(storeName: String): PreferenceStore {
    return IosPreferenceStore(
        defaults = NSUserDefaults.standardUserDefaults,
        prefix = storeName,
    )
}
