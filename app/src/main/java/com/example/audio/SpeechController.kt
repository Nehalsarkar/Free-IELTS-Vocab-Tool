package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SpeechController(context: Context) {
  private var tts: TextToSpeech? = null
  private var isReady = false

  private val _speakingKey = MutableStateFlow<String?>(null)
  val speakingKey: StateFlow<String?> = _speakingKey.asStateFlow()

  init {
    tts = TextToSpeech(context.applicationContext) { status ->
      isReady = status == TextToSpeech.SUCCESS
      if (isReady) {
        tts?.language = Locale.US
        tts?.setOnUtteranceProgressListener(
          object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
              _speakingKey.value = utteranceId
            }

            override fun onDone(utteranceId: String?) {
              if (_speakingKey.value == utteranceId) {
                _speakingKey.value = null
              }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
              if (_speakingKey.value == utteranceId) {
                _speakingKey.value = null
              }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
              if (_speakingKey.value == utteranceId) {
                _speakingKey.value = null
              }
            }
          }
        )
      }
    }
  }

  fun speak(
    text: String,
    utteranceKey: String,
    accentCode: String,
    speed: Float,
  ) {
    val engine = tts ?: return
    if (!isReady) return
    val locale = if (accentCode == "UK") Locale.UK else Locale.US
    engine.language = locale
    engine.setSpeechRate(speed.coerceIn(0.65f, 1.5f))
    _speakingKey.value = utteranceKey
    engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceKey)
  }

  fun stop() {
    tts?.stop()
    _speakingKey.value = null
  }

  fun release() {
    tts?.stop()
    tts?.shutdown()
    tts = null
    isReady = false
  }
}
