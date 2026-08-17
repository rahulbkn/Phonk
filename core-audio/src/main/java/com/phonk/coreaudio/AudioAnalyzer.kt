package com.phonk.coreaudio

import com.phonk.coreproject.AudioTrack

interface AudioAnalyzer {
    suspend fun load(track: AudioTrack)
    suspend fun startAnalysis()
    suspend fun stopAnalysis()
    suspend fun seekTo(positionMs: Long)
    fun getState(): kotlinx.coroutines.flow.StateFlow<AnalysisState>
    fun events(): kotlinx.coroutines.flow.Flow<AudioEvent>
}

data class AnalysisState(
    val progress: Float = 0f,
    val isAnalyzing: Boolean = false,
    val error: String? = null
)

sealed class AudioEvent {
    data class OnBeat(val strength: Float, val timeMs: Long) : AudioEvent()
    data class OnBassHit(val energy: Float, val timeMs: Long) : AudioEvent()
    data class OnSnareHit(val energy: Float, val timeMs: Long) : AudioEvent()
    data class OnHiHatHit(val energy: Float, val timeMs: Long) : AudioEvent()
    data class OnIntensityChanged(val level: Float, val timeMs: Long) : AudioEvent()
    data class OnSectionChanged(val sectionType: String, val timeMs: Long) : AudioEvent()
}

data class AudioBuffer(
    val samples: FloatArray,
    val sampleRate: Int,
    val channelCount: Int
)

data class SpectrumFrame(
    val bands: FloatArray,
    val timestampMs: Long
)

data class BeatEvent(
    val timeMs: Long,
    val strength: Float,
    val type: BeatType
)

enum class BeatType { KICK, SNARE, HI_HAT, UNKNOWN }

data class TempoProfile(
    val bpm: Float,
    val confidence: Float,
    val beatIntervalMs: Long
)
