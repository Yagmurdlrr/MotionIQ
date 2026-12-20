package com.yagmurdlr.motioniq.ui.workout

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceCoach(context: Context) : TextToSpeech.OnInitListener {

    private val tts = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var lastWarning = 0L
    private var lastFeedback = 0L

    @Volatile
    var enabled = true

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.forLanguageTag("tr-TR")
            ready = true
        }
    }

    fun sayRep(count: Int) {
        say(count.toString(), TextToSpeech.QUEUE_FLUSH)
    }

    fun warnLowConfidence() {
        val now = System.currentTimeMillis()
        if (now - lastWarning < 6000) return
        lastWarning = now
        say("Seni net göremiyorum", TextToSpeech.QUEUE_ADD)
    }

    fun sayFeedback(text: String) {
        val now = System.currentTimeMillis()
        if (now - lastFeedback < 3000) return
        lastFeedback = now
        say(text, TextToSpeech.QUEUE_ADD)
    }

    private fun say(text: String, mode: Int) {
        if (ready && enabled) tts.speak(text, mode, null, text)
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
