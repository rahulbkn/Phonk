package com.phonk.coreexport

import com.phonk.coreproject.ExportSettings
import com.phonk.coreproject.Project
import kotlinx.coroutines.flow.Flow

interface ExportService {
    suspend fun startExport(job: ExportJob): Flow<ExportProgress>
    suspend fun cancelExport(jobId: String)
}

data class ExportJob(
    val id: String,
    val project: Project,
    val outputPath: String,
    val settings: ExportSettings,
    val beatStrengthMap: Map<Long, Float> = emptyMap()
)

sealed class ExportProgress {
    object Idle : ExportProgress()
    data class Rendering(val progress: Float, val currentFrame: Int, val totalFrames: Int) : ExportProgress()
    data class Encoding(val progress: Float) : ExportProgress()
    data class Complete(val outputPath: String) : ExportProgress()
    data class Failed(val error: String, val cause: Throwable? = null) : ExportProgress()
}
