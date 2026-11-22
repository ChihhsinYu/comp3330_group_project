package com.example.myapplication.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.myapplication.util.LocaleHelper
import java.util.Locale

/**
 * Wraps Android's TextToSpeech engine to narrate route steps and obstacle warnings
 * in English or Hong Kong Cantonese depending on [LocaleHelper].
 */
class VoiceGuidanceManager(context: Context) {

    private val appContext = context.applicationContext
    private var isReady = false
    private val pendingUtterances = mutableListOf<String>()

    private val tts: TextToSpeech = TextToSpeech(appContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            applySelectedLanguage()
            pendingUtterances.forEach { speakNow(it) }
            pendingUtterances.clear()
        } else {
            Log.e("VoiceGuidanceManager", "TTS initialization failed with status: $status")
        }
    }

    fun applySelectedLanguage() {
        val lang = LocaleHelper.getLanguage(appContext)
        if (lang == "zh") {
            val yueResult = tts.setLanguage(Locale.forLanguageTag("yue-HK"))
            if (yueResult == TextToSpeech.LANG_MISSING_DATA ||
                yueResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                val zhHkResult = tts.setLanguage(Locale("zh", "HK"))
                if (zhHkResult == TextToSpeech.LANG_MISSING_DATA ||
                    zhHkResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    tts.setLanguage(Locale.TRADITIONAL_CHINESE)
                }
            }
        } else {
            tts.setLanguage(Locale.US)
        }
    }

    /** Speak [text] immediately, interrupting any current utterance. Queued if the engine isn't ready yet. */
    fun speak(text: String) {
        if (isReady) speakNow(text) else pendingUtterances.add(text)
    }

    private fun speakNow(text: String) {
        applySelectedLanguage()
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
