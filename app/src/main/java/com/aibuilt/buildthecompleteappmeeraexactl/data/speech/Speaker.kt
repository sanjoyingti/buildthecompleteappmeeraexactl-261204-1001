package com.aibuilt.buildthecompleteappmeeraexactl.data.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.aibuilt.buildthecompleteappmeeraexactl.data.local.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import java.util.UUID

/** Text to speech with a mouth-sync callback so the 3D lips move with the words. */
class Speaker(private val context: Context, private val settings: SettingsStore) :
    TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: (() -> Unit)? = null

    private val _speaking = MutableStateFlow(false)
    val speaking: StateFlow<Boolean> = _speaking

    private val _mouth = MutableStateFlow(0f)
    val mouth: StateFlow<Float> = _mouth

    private var pitch = 1f
    private var rate = 1f
    private var whisperMode = false

    fun init() {
        if (tts == null) tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (!ready) return
        tts?.language = Locale.UK
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { _speaking.value = true }
            override fun onDone(utteranceId: String?) {
                _speaking.value = false
                _mouth.value = 0f
            }
            @Deprecated("old")
            override fun onError(utteranceId: String?) {
                _speaking.value = false
                _mouth.value = 0f
            }
            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                _mouth.value = 0.55f + (start % 4) * 0.11f
            }
        })
        pending?.invoke()
        pending = null
    }

    fun applyVoice(pitchValue: Float, rateValue: Float, whisper: Boolean) {
        pitch = pitchValue
        rate = rateValue
        whisperMode = whisper
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        val run = {
            val effPitch = if (whisperMode) (pitch * 0.82f).coerceAtLeast(0.3f) else pitch
            val effRate = if (whisperMode) (rate * 0.82f).coerceAtLeast(0.3f) else rate
            tts?.setPitch(effPitch.coerceIn(0.3f, 2f))
            tts?.setSpeechRate(effRate.coerceIn(0.3f, 2.5f))
            val id = UUID.randomUUID().toString()
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
        }
        if (ready) run() else pending = run
    }

    fun stop() {
        tts?.stop()
        _speaking.value = false
        _mouth.value = 0f
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}
