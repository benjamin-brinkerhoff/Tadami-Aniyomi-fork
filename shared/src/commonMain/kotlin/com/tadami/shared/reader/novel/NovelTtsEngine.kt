package com.tadami.shared.reader.novel

expect class NovelTtsEngine() {
    fun speak(text: String, rate: Float = 0.5f, pitch: Float = 1.0f)
    fun pause()
    fun resume()
    fun stop()
    fun isSpeaking(): Boolean
    fun availableVoiceCount(): Int
}
