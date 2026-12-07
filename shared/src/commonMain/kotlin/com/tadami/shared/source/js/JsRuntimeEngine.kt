package com.tadami.shared.source.js

/**
 * Multiplatform JavaScript execution engine:
 * - iOS: Native Apple JavaScriptCore (JSContext / JSValue).
 * - Android: Delegates to host QuickJS runtime (or lightweight bridge in tests).
 */
expect class JsRuntimeEngine() {
    fun evaluateToString(script: String): String?
    fun close()
}
