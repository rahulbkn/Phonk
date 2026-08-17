package com.phonk.featureexport

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.phonk.coreaudio.AudioDecoder
import com.phonk.coreaudio.BeatDetector
import com.phonk.coreexport.ExportJob
import com.phonk.coreexport.ExportProgress
import com.phonk.coreexport.ExportService
import com.phonk.coreexport.ExportServiceImpl
import com.phonk.coreproject.Project
import com.phonk.coreproject.ProjectRepository
import com.phonk.coreproject.data.ProjectRepositoryImpl
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

data class ExportState(
    val isExporting: Boolean = false,
    val progress: Float = 0f,
    val outputPath: String? = null,
    val error: String? = null,
    val project: Project? = null
)

class ExportViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(ExportState())
    val state: StateFlow<ExportState> = _state.asStateFlow()

    private val exportService: ExportService = ExportServiceImpl(AudioDecoder(), BeatDetector(), application)
    private val audioDecoder: AudioDecoder = AudioDecoder()
    private val beatDetector: BeatDetector = BeatDetector()
    private val projectRepository: ProjectRepository = ProjectRepositoryImpl()

    private var exportJob: Job? = null

    init {
        viewModelScope.launch {
            val projects = projectRepository.list()
            _state.value = _state.value.copy(project = projects.firstOrNull())
        }
    }

    fun startExport(project: Project) {
        exportJob?.cancel()
        val outputDir = getApplication<Application>().getExternalFilesDir(null)
        val outputFile = File(outputDir, "export_${project.id}.mp4")
        val outputPath = outputFile.absolutePath

        exportJob = viewModelScope.launch {
            val beatStrengthMap = computeBeatStrengthMap(project)
            val job = ExportJob(
                id = java.util.UUID.randomUUID().toString(),
                project = project,
                outputPath = outputPath,
                settings = project.exportSettings,
                beatStrengthMap = beatStrengthMap
            )
            _state.value = _state.value.copy(isExporting = true, error = null)
            exportService.startExport(job).collect { progress ->
                when (progress) {
                    is ExportProgress.Complete -> {
                        _state.value = _state.value.copy(
                            isExporting = false,
                            outputPath = progress.outputPath
                        )
                    }
                    is ExportProgress.Failed -> {
                        _state.value = _state.value.copy(
                            isExporting = false,
                            error = progress.error
                        )
                    }
                    is ExportProgress.Rendering -> {
                        _state.value = _state.value.copy(progress = progress.progress)
                    }
                    else -> {}
                }
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        _state.value = _state.value.copy(isExporting = false)
    }

    private suspend fun computeBeatStrengthMap(project: Project): Map<Long, Float> {
        val audioTrack = project.audioTrack ?: return emptyMap()
        val uri = android.net.Uri.parse(audioTrack.path)
        return try {
            val decoded = audioDecoder.decode(getApplication(), uri) ?: return emptyMap()
            val (beats, _) = beatDetector.detect(decoded.samples, decoded.sampleRate)
            beats.associate { it.timeMs to it.strength }
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
