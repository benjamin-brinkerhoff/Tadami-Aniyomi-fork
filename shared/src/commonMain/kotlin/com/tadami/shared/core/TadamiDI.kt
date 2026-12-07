package com.tadami.shared.core

import kotlin.reflect.KClass

/**
 * KMP-compatible service locator replacing JVM-only Injekt in shared modules.
 */
object TadamiDI {
    private val singletons = mutableMapOf<KClass<*>, Any>()
    private val factories = mutableMapOf<KClass<*>, () -> Any>()

    fun <T : Any> registerSingleton(type: KClass<T>, instance: T) {
        singletons[type] = instance
    }

    inline fun <reified T : Any> registerSingleton(instance: T) {
        registerSingleton(T::class, instance)
    }

    fun <T : Any> registerFactory(type: KClass<T>, factory: () -> T) {
        factories[type] = factory
    }

    inline fun <reified T : Any> registerFactory(noinline factory: () -> T) {
        registerFactory(T::class, factory)
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getOrNull(type: KClass<T>): T? {
        singletons[type]?.let { return it as T }
        val factory = factories[type] ?: return null
        return (factory() as T).also { singletons[type] = it }
    }

    inline fun <reified T : Any> getOrNull(): T? = getOrNull(T::class)

    inline fun <reified T : Any> get(): T =
        getOrNull<T>() ?: error("No binding registered in TadamiDI for ${T::class.simpleName}")

    fun reset() {
        singletons.clear()
        factories.clear()
    }
}
