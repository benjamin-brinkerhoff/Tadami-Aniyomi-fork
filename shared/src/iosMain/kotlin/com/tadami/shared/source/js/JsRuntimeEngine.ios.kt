package com.tadami.shared.source.js

import platform.JavaScriptCore.JSContext

actual class JsRuntimeEngine {
    private var context: JSContext? = JSContext()

    actual fun evaluateToString(script: String): String? {
        val ctx = context ?: error("JsRuntimeEngine is closed")
        ctx.exception = null
        val value = ctx.evaluateScript(script)
        val err = ctx.exception
        if (err != null) {
            error("JavaScriptCore error: $err")
        }
        if (value == null || value.isUndefined || value.isNull) {
            return null
        }
        return value.toString()
    }

    actual fun close() {
        context = null
    }
}
