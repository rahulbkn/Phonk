package com.phonk.featurelibrary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phonk.coreproject.Project
import com.phonk.coreproject.ProjectRepository
import com.phonk.coreproject.data.ProjectRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LibraryState(
    val projects: List<Project> = emptyList(),
    val selectedProject: Project? = null
)

class LibraryViewModel : ViewModel() {
    private val _state = MutableStateFlow(LibraryState())
    val state: StateFlow<LibraryState> = _state.asStateFlow()

    private val projectRepository: ProjectRepository = ProjectRepositoryImpl()

    init {
        loadProjects()
    }

    private fun loadProjects() {
        viewModelScope.launch {
            val projects = projectRepository.list()
            _state.value = _state.value.copy(projects = projects)
        }
    }

    fun selectProject(project: Project) {
        _state.value = _state.value.copy(selectedProject = project)
    }
}
