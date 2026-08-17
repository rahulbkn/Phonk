package com.phonk.coreaudio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder

class AudioDecoder {
    suspend fun decode(context: Context, uri: android.net.Uri): DecodedAudio? = withContext(Dispatchers.IO) {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, uri, null)
        } catch (e: Exception) {
            extractor.release()
            return@withContext null
        }

        var trackIndex = -1
        var mime: String? = null
        var sampleRate = 44100
        var channelCount = 2

        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            mime = format.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("audio/")) {
                trackIndex = i
                sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                channelCount = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                break
            }
        }

        if (trackIndex < 0 || mime == null) {
            extractor.release()
            return@withContext null
        }

        extractor.selectTrack(trackIndex)
        val codec = MediaCodec.createDecoderByType(mime)
        codec.configure(extractor.getTrackFormat(trackIndex), null, null, 0)
        codec.start()

        val samples = mutableListOf<Float>()
        val bufferInfo = MediaCodec.BufferInfo()
        val timeoutUs = 5000L

        var inputEos = false
        while (!inputEos) {
            val inputIndex = codec.dequeueInputBuffer(timeoutUs)
            if (inputIndex >= 0) {
                val inputBuffer = codec.getInputBuffer(inputIndex) ?: continue
                val sampleSize = extractor.readSampleData(inputBuffer, 0)
                if (sampleSize < 0) {
                    codec.queueInputBuffer(inputIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    inputEos = true
                } else {
                    val presentationTimeUs = extractor.sampleTime
                    codec.queueInputBuffer(inputIndex, 0, sampleSize, presentationTimeUs, 0)
                    extractor.advance()
                }
            }

            val outputIndex = codec.dequeueOutputBuffer(bufferInfo, timeoutUs)
            if (outputIndex >= 0) {
                val outputBuffer = codec.getOutputBuffer(outputIndex) ?: continue
                val chunk = ByteArray(bufferInfo.size)
                outputBuffer.get(chunk)
                outputBuffer.clear()

                val shorts = ByteBuffer.wrap(chunk).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                val frame = ShortArray(shorts.remaining())
                shorts.get(frame)

                for (s in frame) {
                    samples.add(s / Short.MAX_VALUE.toFloat())
                }

                codec.releaseOutputBuffer(outputIndex, false)
                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                    break
                }
            }
        }

        codec.stop()
        codec.release()
        extractor.release()

        DecodedAudio(
            samples = samples.toFloatArray(),
            sampleRate = sampleRate,
            channelCount = channelCount
        )
    }
}

data class DecodedAudio(
    val samples: FloatArray,
    val sampleRate: Int,
    val channelCount: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DecodedAudio) return false
        return samples.contentEquals(other.samples) &&
                sampleRate == other.sampleRate &&
                channelCount == other.channelCount
    }

    override fun hashCode(): Int {
        return samples.contentHashCode() + sampleRate + channelCount
    }
}
