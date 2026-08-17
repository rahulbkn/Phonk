package com.phonk.coreexport

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.view.Surface
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class VideoEncoder(
    private val width: Int,
    private val height: Int,
    private val bitrate: Int,
    private val frameRate: Int = 30
) {
    private var codec: MediaCodec? = null
    private var outputFormat: MediaFormat? = null

    suspend fun start(): Surface = suspendCancellableCoroutine { cont ->
        try {
            val format = MediaFormat.createVideoFormat("video/avc", width, height)
            format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            format.setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
            format.setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
            format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)

            codec = MediaCodec.createEncoderByType("video/avc")
            codec?.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = codec?.createInputSurface()
            codec?.start()

            if (inputSurface != null) {
                cont.resume(inputSurface)
            } else {
                cont.resumeWithException(IllegalStateException("Failed to create input surface"))
            }
        } catch (e: Exception) {
            cont.resumeWithException(e)
        }
    }

    fun drainEncoder(): List<EncodedSample> {
        val codec = this.codec ?: return emptyList()
        val bufferInfo = MediaCodec.BufferInfo()
        val samples = mutableListOf<EncodedSample>()

        while (true) {
            val outputIndex = codec.dequeueOutputBuffer(bufferInfo, 0)
            if (outputIndex >= 0) {
                val encodedBytes = codec.getOutputBuffer(outputIndex) ?: continue
                val data = ByteArray(bufferInfo.size)
                encodedBytes.get(data)
                encodedBytes.clear()

                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                    codec.releaseOutputBuffer(outputIndex, false)
                    continue
                }

                if (outputFormat == null) {
                    outputFormat = codec.outputFormat
                }

                samples += EncodedSample(
                    trackIndex = 0,
                    data = data,
                    bufferInfo = bufferInfo
                )
                codec.releaseOutputBuffer(outputIndex, false)

                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                    break
                }
            } else if (outputIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
                break
            }
        }

        return samples
    }

    fun getOutputFormat(): MediaFormat? = outputFormat

    fun signalEndOfStream() {
        codec?.signalEndOfInputStream()
    }

    fun stop() {
        try {
            codec?.stop()
            codec?.release()
        } catch (e: Exception) {
            // ignore
        }
        codec = null
        outputFormat = null
    }
}

data class EncodedSample(
    val trackIndex: Int,
    val data: ByteArray,
    val bufferInfo: MediaCodec.BufferInfo
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EncodedSample) return false
        return trackIndex == other.trackIndex &&
                bufferInfo.offset == other.bufferInfo.offset &&
                bufferInfo.size == other.bufferInfo.size &&
                bufferInfo.presentationTimeUs == other.bufferInfo.presentationTimeUs &&
                bufferInfo.flags == other.bufferInfo.flags &&
                data.contentEquals(other.data)
    }

    override fun hashCode(): Int {
        var result = trackIndex
        result = 31 * result + bufferInfo.hashCode()
        result = 31 * result + data.contentHashCode()
        return result
    }
}
