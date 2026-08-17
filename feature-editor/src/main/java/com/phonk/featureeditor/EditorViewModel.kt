package com.phonk.featureeditor

import android.app.Application
import android.net.Uri
import android.media.MediaMetadataRetriever
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.phonk.coreaudio.AudioAnalyzer
import com.phonk.coreaudio.AudioAnalyzerImpl
import com.phonk.coreaudio.AudioEvent
import com.phonk.coreaudio.AudioPlayer
import com.phonk.coreproject.AudioTrack
import com.phonk.coreproject.Project
import com.phonk.coreproject.ProjectRepository
import com.phonk.coreproject.data.ProjectRepositoryImpl
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class EditorState(
    val project: Project? = null,
    val isPlaying: Boolean = false,
    val currentTimeMs: Long = 0,
    val durationMs: Long = 0,
    val beatStrength: Float = 0f,
    val audioUri: Uri? = null,
    val importedFileName: String? = null,
    val error: String? = null
)

class EditorViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    private val projectRepository: ProjectRepository = ProjectRepositoryImpl()
    private val audioAnalyzer: AudioAnalyzer = AudioAnalyzerImpl(application)
    val audioPlayer: AudioPlayer = AudioPlayer(application)

    private var eventJob: Job? = null
    private var clockJob: Job? = null

    fun loadProject(projectId: String) {
        viewModelScope.launch {
            val project = projectRepository.load(projectId)
            _state.value = _state.value.copy(project = project)
        }
    }

    fun createNewProject(name: String) {
        val project = Project(
            id = java.util.UUID.randomUUID().toString(),
            name = name
        )
        viewModelScope.launch {
            projectRepository.save(project)
            _state.value = _state.value.copy(project = project)
        }
    }

    fun importAudio(uri: Uri) {
        viewModelScope.launch {
            try {
                val fileName = uri.lastPathSegment ?: "audio"
                val duration = getAudioDuration(uri)
                val track = AudioTrack(
                    id = java.util.UUID.randomUUID().toString(),
                    path = uri.toString(),
                    durationMs = duration
                )
                val updatedProject = _state.value.project?.copy(audioTrack = track)
                    ?: Project(id = java.util.UUID.randomUUID().toString(), name = "Imported Project", audioTrack = track)
                projectRepository.save(updatedProject)
                _state.value = _state.value.copy(
                    project = updatedProject,
                    audioUri = uri,
                    importedFileName = fileName,
                    error = null
                )
                audioAnalyzer.load(track)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "Failed to import audio")
            }
        }
    }

    private fun getAudioDuration(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(getApplication(), uri)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val duration = durationStr?.toLongOrNull()
            if (duration == null || duration <= 0L) {
                throw IllegalArgumentException("Unable to read audio duration")
            }
            duration
        } catch (e: Exception) {
            throw IllegalStateException("Cannot load audio file: ${e.message}", e)
        } finally {
            retriever.release()
        }
    }

    fun play() {
        val uri = _state.value.audioUri ?: return
        audioPlayer.play(uri)
        _state.value = _state.value.copy(isPlaying = true)
        viewModelScope.launch {
            audioAnalyzer.startAnalysis()
        }

        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (isActive) {
                _state.value = _state.value.copy(
                    currentTimeMs = audioPlayer.currentPositionMs(),
                    durationMs = audioPlayer.durationMs()
                )
                delay(16)
            }
        }

        eventJob?.cancel()
        eventJob = viewModelScope.launch {
            audioAnalyzer.events().collect { event ->
                val current = _state.value
                val strength = when (event) {
                    is AudioEvent.OnBeat -> event.strength
                    is AudioEvent.OnBassHit -> event.energy
                    is AudioEvent.OnSnareHit -> event.energy
                    is AudioEvent.OnHiHatHit -> event.energy
                    else -> current.beatStrength
                }
                _state.value = current.copy(beatStrength = strength)
            }
        }
    }

    fun pause() {
        audioPlayer.pause()
        viewModelScope.launch {
            audioAnalyzer.stopAnalysis()
        }
        _state.value = _state.value.copy(isPlaying = false)
        clockJob?.cancel()
        eventJob?.cancel()
    }

    fun seekTo(positionMs: Long) {
        audioPlayer.pause()
        viewModelScope.launch {
            audioAnalyzer.seekTo(positionMs)
        }
        _state.value = _state.value.copy(currentTimeMs = positionMs)
        if (_state.value.isPlaying) {
            play()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
        viewModelScope.launch {
            audioAnalyzer.stopAnalysis()
        }
        clockJob?.cancel()
        eventJob?.cancel()
    }
}