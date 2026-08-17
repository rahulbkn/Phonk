package com.phonk.coreaudio

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioAnalyzerTest {
    @Test
    fun `load track sets analyzing state`() = runBlocking {
        val analyzer = AudioAnalyzerImpl()
        val track = AudioTrack("1", "/path/to/audio.mp3", 180000, 44100, 2)
        analyzer.load(track)
        val state = analyzer.getState().first()
        assertEquals(false, state.isAnalyzing)
    }
}
