package com.phonk.coreproject

interface ProjectRepository {
    suspend fun save(project: Project)
    suspend fun load(id: String): Project?
    suspend fun list(): List<Project>
    suspend fun delete(id: String)
    suspend fun migrate(project: Project): Project
}
