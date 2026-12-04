package com.aibuilt.buildthecompleteappmeeraexactl.data.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Wraps Android speech recognition: partial text, final sentence, auto restart. */
class SpeechRecognizerHelper(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null

    private val _listening = MutableStateFlow(false)
    val listening: StateFlow<Boolean> = _listening

    private val _rms = MutableStateFlow(0f)
    val rms: StateFlow<Float> = _rms

    var onSentence: ((String) -> Unit)? = null
    var onPartial: ((String) -> Unit)? = null
    var onError: ((Int) -> Unit)? = null

    fun start(wakeWordMode: Boolean = false) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) return
        if (_listening.value) return
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { _listening.value = true }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {
                    _rms.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                }
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { _listening.value = false }
                override fun onError(error: Int) {
                    _listening.value = false
                    _rms.value = 0f
                    onError?.invoke(error)
                }
                override fun onResults(results: Bundle?) {
                    _listening.value = false
                    val text = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) onSentence?.invoke(text)
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val text = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) onPartial?.invoke(text)
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, if (wakeWordMode) 6000L else 1500L)
        }
        runCatching { recognizer?.startListening(intent) }
    }

    fun stop() {
        runCatching { recognizer?.stopListening() }
        _listening.value = false
        _rms.value = 0f
    }

    fun destroy() {
        runCatching { recognizer?.destroy() }
        recognizer = null
    }
}
