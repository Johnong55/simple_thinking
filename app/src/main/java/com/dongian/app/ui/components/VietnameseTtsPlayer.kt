package com.dongian.app.ui.components

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import java.util.UUID

class VietnameseTtsState {
    var isReady by mutableStateOf(false)
        internal set
    var isSpeaking by mutableStateOf(false)
        internal set
    var isUnavailable by mutableStateOf(false)
        internal set

    internal var engine: TextToSpeech? = null

    fun speak(text: String) {
        val tts = engine ?: return
        if (!isReady || text.isBlank()) return
        isSpeaking = true
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() {
        engine?.stop()
        isSpeaking = false
    }
}

@Composable
fun rememberVietnameseTts(): VietnameseTtsState {
    val context = LocalContext.current
    val state = remember { VietnameseTtsState() }

    DisposableEffect(context) {
        var ttsInstance: TextToSpeech? = null
        ttsInstance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val viLocale = Locale("vi", "VN")
                val res = ttsInstance?.setLanguage(viLocale)
                val supported = res != TextToSpeech.LANG_MISSING_DATA &&
                    res != TextToSpeech.LANG_NOT_SUPPORTED
                if (supported) {
                    ttsInstance?.setSpeechRate(1.02f)
                    ttsInstance?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            state.isSpeaking = true
                        }

                        override fun onDone(utteranceId: String?) {
                            state.isSpeaking = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            state.isSpeaking = false
                        }
                    })
                    state.isReady = true
                } else {
                    state.isUnavailable = true
                }
            } else {
                state.isUnavailable = true
            }
        }
        state.engine = ttsInstance

        onDispose {
            ttsInstance?.stop()
            ttsInstance?.shutdown()
            state.engine = null
            state.isReady = false
            state.isSpeaking = false
        }
    }

    return state
}
