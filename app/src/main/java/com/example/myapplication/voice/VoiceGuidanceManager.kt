package com.example.myapplication.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Wraps Android's TextToSpeech engine to narrate route steps and obstacle warnings.
 * Call [shutdown] from the owning Fragment/Activity's onDestroyView/onDestroy.
 */
class VoiceGuidanceManager(context: Context) {

    private var isReady = false
    private val pendingUtterances = mutableListOf<String>()

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            pendingUtterances.forEach { speakNow(it) }
            pendingUtterances.clear()
        }
    }

    init {
        tts.language = Locale.getDefault()
    }

    /** Speak [text] immediately, interrupting any current utterance. Queued if the engine isn't ready yet. */
    fun speak(text: String) {
        if (isReady) speakNow(text) else pendingUtterances.add(text)
    }

    private fun speakNow(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
