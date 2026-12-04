package com.aibuilt.buildthecompleteappmeeraexactl.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

class Speaker(private val context: Context, private val settings: SettingsStore) {

    private var engine: TextToSpeech? = null
    private var ready = false
    private val _mouth = MutableStateFlow(0f)

    /** 0..1 how open her mouth should be right now. */
    val mouth: StateFlow<Float> = _mouth

    fun init() {
        if (engine != null) return
        engine = TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) applyVoice(settings.current().pitch, settings.current().speechRate)
        }
        engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _mouth.value = 0.15f
            }

            override fun onDone(utteranceId: String?) {
                _mouth.value = 0f
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _mouth.value = 0f
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                _mouth.value = 0.55f + ((start % 3) * 0.15f)
            }
        })
    }

    fun applyVoice(pitch: Float, rate: Float) {
        val e = engine ?: return
        runCatching {
            e.setPitch(pitch.coerceIn(0.4f, 2.2f))
            e.setSpeechRate(rate.coerceIn(0.5f, 2f))
            e.setLanguage(Locale.UK)
        }
    }

    fun speak(text: String, pitchScale: Float = 1f, rateScale: Float = 1f) {
        if (text.isBlank()) return
        val s = settings.current()
        init()
        val e = engine ?: return
        runCatching {
            applyVoice(s.pitch * pitchScale, s.speechRate * rateScale)
            e.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), "meera_" + System.currentTimeMillis())
        }
        _mouth.value = 0.3f
    }

    fun stop() {
        runCatching { engine?.stop() }
        _mouth.value = 0f
    }

    fun shutdown() {
        runCatching { engine?.stop() }
        runCatching { engine?.shutdown() }
        engine = null
        ready = false
    }
}

class SpeechRecognizerHelper(private val context: Context) {

    var onResult: ((String) -> Unit)? = null
    var onPartial: ((String) -> Unit)? = null
    var onError: ((String) -> Unit)? = null
    var onLevel: ((Float) -> Unit)? = null
    var onListeningChanged: ((Boolean) -> Unit)? = null
    var wakeWord: String? = null

    private var recognizer: SpeechRecognizer? = null
    private var running = false

    fun start() {
        if (running) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError?.invoke("No speech service on this phone")
            return
        }
        runCatching {
            val r = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = r
            r.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    running = true
                    onListeningChanged?.invoke(true)
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) {
                    onLevel?.invoke(((rmsdB + 2f) / 12f).coerceIn(0f, 1f))
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    onListeningChanged?.invoke(false)
                }

                override fun onError(error: Int) {
                    running = false
                    onListeningChanged?.invoke(false)
                    onError?.invoke("Speech error $error")
                }

                override fun onResults(results: Bundle?) {
                    running = false
                    onListeningChanged?.invoke(false)
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) onResult?.invoke(text)
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) onPartial?.invoke(text)
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.UK.toString())
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            r.startListening(intent)
            running = true
        }.onFailure {
            running = false
            onError?.invoke(it.message ?: "Could not start listening")
        }
    }

    fun stop() {
        running = false
        runCatching { recognizer?.stopListening() }
        runCatching { recognizer?.cancel() }
        onListeningChanged?.invoke(false)
    }

    fun destroy() {
        stop()
        runCatching { recognizer?.destroy() }
        recognizer = null
    }
}
