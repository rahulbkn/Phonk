package com.phonk.coreproject.data

import com.google.gson.Gson
import com.phonk.coreproject.Project
import com.phonk.coreproject.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

class ProjectRepositoryImpl(
    private val gson: Gson = Gson()
) : ProjectRepository {
    private val stateFlow = MutableStateFlow<List<Project>>(emptyList())

    override suspend fun save(project: Project) {
        val json = gson.toJson(project)
        val file = getProjectFile(project.id)
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            file.writeText(json)
        }
        refreshProjects()
    }

    override suspend fun load(id: String): Project? {
        val file = getProjectFile(id)
        if (!file.exists()) return null
        return withContext(kotlinx.coroutines.Dispatchers.IO) {
            val json = file.readText()
            gson.fromJson(json, Project::class.java)
        }
    }

    override suspend fun list(): List<Project> {
        refreshProjects()
        return stateFlow.value
    }

    override suspend fun delete(id: String) {
        val file = getProjectFile(id)
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            file.delete()
        }
        refreshProjects()
    }

    override suspend fun migrate(project: Project): Project = project

    private fun getProjectFile(id: String): File {
        val dir = File(System.getProperty("user.home"), ".phonk/projects")
        dir.mkdirs()
        return File(dir, "$id.json")
    }

    private suspend fun refreshProjects() {
        val dir = File(System.getProperty("user.home"), ".phonk/projects")
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            val projects = dir.listFiles()?.mapNotNull { file ->
                runCatching {
                    gson.fromJson(file.readText(), Project::class.java)
                }.getOrNull()
            } ?: emptyList()
            stateFlow.value = projects
        }
    }
}
