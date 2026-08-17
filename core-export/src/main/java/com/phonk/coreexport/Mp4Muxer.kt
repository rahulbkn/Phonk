package com.phonk.coreexport

import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.nio.ByteBuffer

class Mp4Muxer(private val outputPath: String) {
    private var muxer: MediaMuxer? = null
    private var videoTrackIndex = -1
    private var audioTrackIndex = -1
    private var started = false

    fun addVideoTrack(format: MediaFormat) {
        muxer = MediaMuxer(outputPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        videoTrackIndex = muxer!!.addTrack(format)
    }

    fun addAudioTrack(format: MediaFormat) {
        muxer = muxer ?: MediaMuxer(outputPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        audioTrackIndex = muxer!!.addTrack(format)
    }

    fun start() {
        if (started) return
        muxer?.start()
        started = true
    }

    fun writeSample(trackIndex: Int, buffer: ByteBuffer, info: MediaCodec.BufferInfo) {
        if (!started) {
            start()
        }
        muxer?.writeSampleData(trackIndex, buffer, info)
    }

    fun stop() {
        try {
            if (started) {
                muxer?.stop()
            }
        } catch (e: Exception) {
            // ignore
        }
        try {
            muxer?.release()
        } catch (e: Exception) {
            // ignore
        }
        muxer = null
        started = false
    }
}
