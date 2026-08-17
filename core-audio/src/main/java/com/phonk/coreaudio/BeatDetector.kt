package com.phonk.coreaudio

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

class BeatDetector {
    fun detect(samples: FloatArray, sampleRate: Int): Pair<List<BeatEvent>, TempoProfile?> {
        val windowSize = 1024
        val hopSize = 512
        val numWindows = (samples.size - windowSize) / hopSize

        val energies = FloatArray(numWindows)
        val spectralFlux = FloatArray(numWindows)

        val fft = FFT(windowSize)

        var prevMagnitudes: FloatArray? = null

        for (i in 0 until numWindows) {
            val start = i * hopSize
            val chunk = FloatArray(windowSize) { idx ->
                val pos = start + idx
                if (pos < samples.size) samples[pos] else 0f
            }

            fft.forward(chunk)
            val magnitudes = fft.magnitudes()

            if (prevMagnitudes != null) {
                var flux = 0f
                for (k in magnitudes.indices) {
                    val diff = magnitudes[k] - prevMagnitudes!![k]
                    flux += if (diff > 0) diff else 0f
                }
                spectralFlux[i] = flux
            }

            var energy = 0f
            for (sample in chunk) {
                energy += sample * sample
            }
            energies[i] = sqrt(energy / windowSize)

            prevMagnitudes = magnitudes
        }

        val beats = mutableListOf<BeatEvent>()
        val threshold = spectralFlux.filter { it > 0 }.average().toFloat() * 1.2f

        var lastBeatWindow = -999
        val minWindowGap = (sampleRate * 0.2f / hopSize).toInt()

        for (i in spectralFlux.indices) {
            if (spectralFlux[i] > threshold && i - lastBeatWindow > minWindowGap) {
                val timeMs = (i * hopSize * 1000L) / sampleRate
                val strength = (spectralFlux[i] / (threshold * 2f)).coerceIn(0f, 1f)
                beats += BeatEvent(timeMs = timeMs, strength = strength, type = BeatType.UNKNOWN)
                lastBeatWindow = i
            }
        }

        val bpm = estimateBpm(beats)
        val beatIntervalMs = if (bpm > 0) (60_000f / bpm).toLong() else 0L

        return beats to TempoProfile(
            bpm = bpm,
            confidence = if (beats.isNotEmpty()) 0.7f else 0f,
            beatIntervalMs = beatIntervalMs
        )
    }

    private fun estimateBpm(beats: List<BeatEvent>): Float {
        if (beats.size < 2) return 0f
        val intervals = mutableListOf<Long>()
        for (i in 1 until beats.size) {
            intervals += beats[i].timeMs - beats[i - 1].timeMs
        }
        val avgInterval = intervals.average().toFloat()
        return if (avgInterval > 0) 60_000f / avgInterval else 0f
    }
}
