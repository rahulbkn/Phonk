package com.phonk.coreexport

import android.content.Context
import android.net.Uri
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.view.Surface
import com.phonk.coreaudio.AudioDecoder
import com.phonk.coreaudio.BeatDetector
import com.phonk.coreproject.ExportSettings
import com.phonk.coreproject.Project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

class ExportServiceImpl(
    private val audioDecoder: AudioDecoder = AudioDecoder(),
    private val beatDetector: BeatDetector = BeatDetector(),
    private val context: Context
) : ExportService {
    override suspend fun startExport(job: ExportJob): Flow<ExportProgress> = flow {
        emit(ExportProgress.Rendering(0f, 0, 100))

        val totalDurationMs = job.project.audioTrack?.durationMs ?: 5000L
        val fps = job.settings.fps
        val totalFrames = (totalDurationMs * fps / 1000L).toInt()

        val encoder = VideoEncoder(
            width = job.settings.width,
            height = job.settings.height,
            bitrate = job.settings.videoBitrate,
            frameRate = fps
        )

        var muxer: MediaMuxer? = null
        var muxerStarted = false

        try {
            val inputSurface = encoder.start()
            val renderer = ExportRenderer(job.settings.width, job.settings.height)
            renderer.init(inputSurface)

            muxer = MediaMuxer(job.outputPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            var currentFrame = 0
            val frameDurationMs = 1000L / fps

            while (currentFrame * frameDurationMs < totalDurationMs) {
                val timestampMs = currentFrame * frameDurationMs
                val beatStrength = job.beatStrengthMap[timestampMs] ?: 0f
                renderer.renderFrame(timestampMs, beatStrength)

                val samples = encoder.drainEncoder()
                for (sample in samples) {
                    if (!muxerStarted) {
                        val format = encoder.getOutputFormat()
                            ?: continue
                        muxer!!.addTrack(format)
                        muxer!!.start()
                        muxerStarted = true
                    }
                    muxer!!.writeSampleData(sample.trackIndex, ByteBuffer.wrap(sample.data), sample.bufferInfo)
                }

                currentFrame++
                val progress = currentFrame.toFloat() / totalFrames
                emit(ExportProgress.Rendering(progress.coerceAtMost(1f), currentFrame, totalFrames))
                if (currentFrame % 30 == 0) {
                    kotlinx.coroutines.delay(1)
                }
            }

            encoder.signalEndOfStream()
            var samples = encoder.drainEncoder()
            while (samples.isNotEmpty()) {
                for (sample in samples) {
                    muxer!!.writeSampleData(sample.trackIndex, ByteBuffer.wrap(sample.data), sample.bufferInfo)
                }
                samples = encoder.drainEncoder()
            }

            renderer.release()
            inputSurface.release()

            job.project.audioTrack?.let { track ->
                try {
                    withContext(Dispatchers.IO) {
                        appendAudioTrack(android.net.Uri.parse(track.path), job.outputPath)
                    }
                } catch (e: Exception) {
                    // audio append failed, export without audio
                }
            }

            emit(ExportProgress.Complete(job.outputPath))
        } catch (e: Exception) {
            emit(ExportProgress.Failed(e.message ?: "Export failed", e))
        } finally {
            encoder.stop()
            try {
                if (muxerStarted) {
                    muxer?.stop()
                }
                muxer?.release()
            } catch (e: Exception) {
                // ignore
            }
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun cancelExport(jobId: String) {
        // No-op: cancellation is handled at the ViewModel level
    }

    private suspend fun appendAudioTrack(sourceUri: android.net.Uri, outputPath: String) = withContext(Dispatchers.IO) {
        val tempOutput = outputPath + ".tmp"
        val extractor = MediaExtractor()
        extractor.setDataSource(context, sourceUri, null)

        var audioTrackIndex = -1
        val audioFormat: MediaFormat? = run {
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    extractor.selectTrack(i)
                    audioTrackIndex = i
                    return@run format
                }
            }
            null
        }

        if (audioFormat == null) {
            extractor.release()
            return@withContext
        }

        val muxer = MediaMuxer(tempOutput, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val addedAudioTrackIndex = muxer.addTrack(audioFormat)

        val srcExtractor = MediaExtractor()
        srcExtractor.setDataSource(outputPath)
        var videoTrackIndex = -1
        var videoFormat: MediaFormat? = null
        for (i in 0 until srcExtractor.trackCount) {
            val format = srcExtractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("video/")) {
                videoTrackIndex = i
                videoFormat = format
                break
            }
        }

        if (videoFormat != null) {
            muxer.addTrack(videoFormat)
        }

        muxer.start()

        val buffer = ByteBuffer.allocate(64 * 1024)
        val bufferInfo = MediaCodec.BufferInfo()

        if (videoTrackIndex >= 0) {
            srcExtractor.selectTrack(videoTrackIndex)
            while (true) {
                val sampleSize = srcExtractor.readSampleData(buffer, 0)
                if (sampleSize < 0) break
                bufferInfo.offset = 0
                bufferInfo.size = sampleSize
                bufferInfo.presentationTimeUs = srcExtractor.sampleTime
                bufferInfo.flags = srcExtractor.sampleFlags
                muxer.writeSampleData(videoTrackIndex, buffer, bufferInfo)
                srcExtractor.advance()
            }
        }

        while (true) {
            val sampleSize = extractor.readSampleData(buffer, 0)
            if (sampleSize < 0) break
            bufferInfo.offset = 0
            bufferInfo.size = sampleSize
            bufferInfo.presentationTimeUs = extractor.sampleTime
            bufferInfo.flags = extractor.sampleFlags
            muxer.writeSampleData(addedAudioTrackIndex, buffer, bufferInfo)
            extractor.advance()
        }

        muxer.stop()
        muxer.release()
        extractor.release()
        srcExtractor.release()

        File(outputPath).delete()
        File(tempOutput).renameTo(File(outputPath))
    }
}
