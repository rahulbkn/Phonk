package com.phonk

import android.app.Application
import com.phonk.coreaudio.AudioAnalyzer
import com.phonk.coreaudio.AudioAnalyzerImpl
import com.phonk.coreaudio.AudioDecoder
import com.phonk.coreaudio.AudioPlayer
import com.phonk.coreaudio.BeatDetector
import com.phonk.coreproject.ProjectRepository
import com.phonk.coreproject.data.ProjectRepositoryImpl
import com.phonk.coreexport.ExportService
import com.phonk.coreexport.ExportServiceImpl

object ServiceLocator {
    lateinit var application: Application
    val projectRepository: ProjectRepository by lazy { ProjectRepositoryImpl() }
    val audioAnalyzer: AudioAnalyzer by lazy { AudioAnalyzerImpl(application) }
    val audioDecoder: AudioDecoder by lazy { AudioDecoder() }
    val beatDetector: BeatDetector by lazy { BeatDetector() }
    val audioPlayer: AudioPlayer by lazy { AudioPlayer(application) }
    val exportService: ExportService by lazy { ExportServiceImpl(audioDecoder, beatDetector, application) }
}
