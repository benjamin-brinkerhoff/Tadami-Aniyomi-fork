package com.tadami.shared.reader.novel

import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance

actual class NovelTtsEngine {
    private val synthesizer = AVSpeechSynthesizer()

    actual fun speak(text: String, rate: Float, pitch: Float) {
        if (text.isBlank()) return
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        val utterance = AVSpeechUtterance(string = text).apply {
            this.rate = rate.coerceIn(0.1f, 1.0f)
            this.pitchMultiplier = pitch.coerceIn(0.5f, 2.0f)
            this.voice = AVSpeechSynthesisVoice.voiceWithLanguage("en-US")
        }
        synthesizer.speakUtterance(utterance)
    }

    actual fun pause() {
        synthesizer.pauseSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryWord)
    }

    actual fun resume() {
        synthesizer.continueSpeaking()
    }

    actual fun stop() {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }

    actual fun isSpeaking(): Boolean = synthesizer.isSpeaking()

    actual fun availableVoiceCount(): Int = AVSpeechSynthesisVoice.speechVoices().size
}
