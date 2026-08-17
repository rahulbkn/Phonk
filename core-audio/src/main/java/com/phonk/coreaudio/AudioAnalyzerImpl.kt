package com.phonk.coreaudio

import android.content.Context
import com.phonk.coreproject.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class AudioAnalyzerImpl(private val context: Context) : AudioAnalyzer {
    private var scope: CoroutineScope? = CoroutineScope(Dispatchers.Default + Job())
    private var analysisJob: Job? = null

    private val _state = MutableStateFlow(AnalysisState())
    override fun getState(): StateFlow<AnalysisState> = _state

    private val _events = MutableSharedFlow<AudioEvent>(extraBufferCapacity = 64)
    override fun events(): Flow<AudioEvent> = _events.asSharedFlow()

    private var decodedAudio: DecodedAudio? = null
    private var beats: List<BeatEvent> = emptyList()
    private var tempo: TempoProfile? = null
    private var playbackStartTimeMs: Long = 0L
    private var playbackOffsetMs: Long = 0L
    private var isPlaying = false

    override suspend fun load(track: AudioTrack) {
        stopAnalysis()
        _state.value = AnalysisState(isAnalyzing = true, progress = 0f)
        val decoder = AudioDecoder()
        val uri = android.net.Uri.parse(track.path)
        val audio = decoder.decode(context, uri)
        decodedAudio = audio

        if (audio == null) {
            _state.value = AnalysisState(isAnalyzing = false, error = "Failed to decode audio")
            return
        }

        val detector = BeatDetector()
        val (detectedBeats, detectedTempo) = detector.detect(audio.samples, audio.sampleRate)
        beats = detectedBeats
        tempo = detectedTempo

        _state.value = AnalysisState(isAnalyzing = false, progress = 1f)
    }

    override suspend fun startAnalysis() {
        stopAnalysis()
        if (scope == null) {
            scope = CoroutineScope(Dispatchers.Default + Job())
        }
        isPlaying = true
        playbackStartTimeMs = System.currentTimeMillis() - playbackOffsetMs
        analysisJob = scope!!.launch {
            while (isActive && isPlaying) {
                val currentMs = System.currentTimeMillis() - playbackStartTimeMs
                val currentSec = currentMs / 1000.0

                val audio = decodedAudio
                if (audio != null) {
                    val samplePos = ((currentSec * audio.sampleRate).toLong()).coerceAtLeast(0L)
                    val windowSize = 1024
                    val start = (samplePos - windowSize / 2).toInt().coerceAtLeast(0)
                    val end = (start + windowSize).coerceAtMost(audio.samples.size)

                    if (start < end) {
                        val window = FloatArray(windowSize) { idx ->
                            val pos = start + idx
                            if (pos < end) audio.samples[pos] else 0f
                        }
                        var energy = 0.0
                        for (sample in window) {
                            energy += sample * sample
                        }
                        val rms = sqrt(energy / windowSize).toFloat()
                        _events.emit(AudioEvent.OnIntensityChanged(rms, currentMs))
                    }
                }

                for (beat in beats) {
                    if (beat.timeMs in (currentMs - 20) until currentMs) {
                        val bandEnergy = computeBandEnergy(beat.timeMs)
                        when {
                            bandEnergy["bass"]!! > 0.6f -> _events.emit(AudioEvent.OnBassHit(bandEnergy["bass"]!!, beat.timeMs))
                            bandEnergy["mid"]!! > 0.5f -> _events.emit(AudioEvent.OnSnareHit(bandEnergy["mid"]!!, beat.timeMs))
                            bandEnergy["high"]!! > 0.4f -> _events.emit(AudioEvent.OnHiHatHit(bandEnergy["high"]!!, beat.timeMs))
                            else -> _events.emit(AudioEvent.OnBeat(beat.strength, beat.timeMs))
                        }
                    }
                }

                delay(16)
            }
        }
    }

    override suspend fun stopAnalysis() {
        isPlaying = false
        analysisJob?.cancel()
        analysisJob = null
        scope?.cancel()
        scope = null
    }

    override suspend fun seekTo(positionMs: Long) {
        playbackOffsetMs = positionMs
        playbackStartTimeMs = System.currentTimeMillis() - positionMs
    }

    private fun computeBandEnergy(timeMs: Long): Map<String, Float> {
        val audio = decodedAudio ?: return mapOf("bass" to 0f, "mid" to 0f, "high" to 0f)
        val sampleIndex = ((timeMs / 1000.0) * audio.sampleRate).toLong().toInt().coerceAtLeast(0)
        val fftSize = 1024
        val start = (sampleIndex - fftSize / 2).coerceAtLeast(0)
        val end = (start + fftSize).coerceAtMost(audio.samples.size)
        if (start >= end) return mapOf("bass" to 0f, "mid" to 0f, "high" to 0f)

        val window = FloatArray(fftSize) { idx ->
            val pos = start + idx
            if (pos < end) audio.samples[pos] else 0f
        }

        val fft = FFT(fftSize)
        fft.forward(window)
        val magnitudes = fft.magnitudes()

        val bins = magnitudes.size
        val bassEnd = (bins * 0.1).toInt()
        val midEnd = (bins * 0.5).toInt()

        var bassSum = 0.0
        var midSum = 0.0
        var highSum = 0.0
        for (i in magnitudes.indices) {
            when {
                i < bassEnd -> bassSum += magnitudes[i]
                i < midEnd -> midSum += magnitudes[i]
                else -> highSum += magnitudes[i]
            }
        }
        val bass = (bassSum / bassEnd).toFloat()
        val mid = (midSum / (midEnd - bassEnd)).toFloat()
        val high = (highSum / (bins - midEnd)).toFloat()

        return mapOf("bass" to bass, "mid" to mid, "high" to high)
    }
}
