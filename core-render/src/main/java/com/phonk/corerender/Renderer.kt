package com.phonk.corerender

import android.opengl.GLSurfaceView
import com.phonk.coreproject.Project

interface Renderer : GLSurfaceView.Renderer {
    fun attach(project: Project)
    fun renderFrame(timestampMs: Long, width: Int, height: Int): RenderResult
    fun release()
}

data class RenderResult(
    val frameData: ByteArray,
    val width: Int,
    val height: Int,
    val timestampMs: Long
)

interface Effect {
    fun apply(params: Map<String, Float>)
    fun release()
}
