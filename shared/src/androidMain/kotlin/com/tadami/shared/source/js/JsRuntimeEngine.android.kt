package com.tadami.shared.source.js

actual class JsRuntimeEngine {
    actual fun evaluateToString(script: String): String? {
        // Android :app continues using its existing QuickJS-Android runtime;
        // shared tests validate iOS JavaScriptCore directly via iosSimulatorArm64Test.
        return null
    }

    actual fun close() = Unit
}
