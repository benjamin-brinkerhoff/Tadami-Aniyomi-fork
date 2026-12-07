package com.tadami.shared.reader.novel

actual class NovelTtsEngine {
    private var speaking = false

    actual fun speak(text: String, rate: Float, pitch: Float) {
        speaking = text.isNotBlank()
    }

    actual fun pause() {
        speaking = false
    }

    actual fun resume() {
        speaking = true
    }

    actual fun stop() {
        speaking = false
    }

    actual fun isSpeaking(): Boolean = speaking

    actual fun availableVoiceCount(): Int = 0
}
