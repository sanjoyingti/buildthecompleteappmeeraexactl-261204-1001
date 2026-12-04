package com.aibuilt.buildthecompleteappmeeraexactl.engine

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.audiofx.Visualizer
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Listens to the beat of a chosen song (or the microphone) and emits pulses
 * between 0 and 1 that the animation uses. Falls back to a steady tempo if the
 * phone refuses the analyser.
 */
class BeatEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _beat = MutableStateFlow(0f)
    val beat: StateFlow<Float> = _beat

    private val _bpm = MutableStateFlow(112f)
    val bpm: StateFlow<Float> = _bpm

    private var player: MediaPlayer? = null
    private var visualizer: Visualizer? = null
    private var record: AudioRecord? = null
    private var recordJob: Job? = null
    private var fallbackJob: Job? = null
    private var decayJob: Job? = null
    private var running = false

    private var average = 0f
    private var lastBeatAt = 0L

    private fun pulse(strength: Float) {
        val now = System.currentTimeMillis()
        if (now - lastBeatAt < 180) return
        lastBeatAt = now
        _beat.value = strength.coerceIn(0.35f, 1f)
        decayJob?.cancel()
        decayJob = scope.launch {
            delay(140)
            _beat.value = 0f
        }
    }

    private fun energy(buf: ByteArray): Float {
        var sum = 0.0
        for (b in buf) {
            val v = (b.toInt() and 0xFF) - 128
            sum += v * v
        }
        return sqrt(sum / buf.size.coerceAtLeast(1)).toFloat()
    }

    private fun judge(e: Float) {
        average = average * 0.92f + e * 0.08f
        if (e > average * 1.45f && e > 6f) pulse(0.5f + (e / (average + 1f)).coerceIn(0f, 0.5f))
    }

    fun startSong(uri: Uri) {
        stop()
        running = true
        runCatching {
            player = MediaPlayer().apply {
                setDataSource(context, uri)
                prepare()
                isLooping = false
                start()
            }
            val session = player?.audioSessionId ?: 0
            if (session != 0) {
                runCatching {
                    visualizer = Visualizer(session).apply {
                        captureSize = Visualizer.getCaptureSizeRange()[0]
                        setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                            override fun onWaveFormDataCapture(v: Visualizer?, bytes: ByteArray?, rate: Int) {
                                if (bytes != null && running && _bpm.value >= 0f) judge(energy(bytes))
                            }
                            override fun onFftDataCapture(v: Visualizer?, fft: ByteArray?, rate: Int) = Unit
                        }, Visualizer.getMaxCaptureRate() / 2, true, false)
                        enabled = true
                    }
                }.onFailure { startFallback() }
            } else startFallback()
        }.onFailure { startFallback() }
    }

    fun startMic() {
        stop()
        running = true
        recordJob = scope.launch {
            val minBuf = AudioRecord.getMinBufferSize(
                8000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)
            val rec = runCatching {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC, 8000,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minBuf * 2
                )
            }.getOrNull()
            if (rec == null || rec.state != AudioRecord.STATE_INITIALIZED) {
                startFallback()
                return@launch
            }
            record = rec
            runCatching { rec.startRecording() }
            val buffer = ShortArray(minBuf)
            while (running) {
                val read = runCatching { rec.read(buffer, 0, buffer.size) }.getOrDefault(0)
                if (read > 0) {
                    var sum = 0.0
                    for (i in 0 until read) {
                        val v = buffer[i].toFloat() / 32768f
                        sum += (v * v).toDouble()
                    }
                    judge((sqrt(sum / read) * 400f).toFloat())
                } else {
                    delay(12)
                }
            }
        }
    }

    private fun startFallback() {
        fallbackJob?.cancel()
        fallbackJob = scope.launch {
            while (running) {
                val period = (60_000f / _bpm.value.coerceIn(60f, 170f)).toLong()
                pulse(0.7f)
                delay(period)
            }
        }
    }

    fun setTempo(bpm: Float) {
        _bpm.value = bpm.coerceIn(60f, 170f)
    }

    fun stop() {
        running = false
        fallbackJob?.cancel()
        fallbackJob = null
        decayJob?.cancel()
        _beat.value = 0f
        runCatching { visualizer?.enabled = false; visualizer?.release() }
        visualizer = null
        runCatching { player?.stop(); player?.release() }
        player = null
        recordJob?.cancel()
        recordJob = null
        runCatching { record?.stop(); record?.release() }
        record = null
    }

    companion object {
        fun isQuiet(e: Float) = abs(e) < 0.01f
    }
}
