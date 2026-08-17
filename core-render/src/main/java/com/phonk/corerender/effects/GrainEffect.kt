package com.phonk.corerender.effects

import com.phonk.corerender.Effect as RenderEffect

class GrainEffect : RenderEffect {
    private var intensity: Float = 0f
    private var time: Long = 0
    
    override fun apply(params: Map<String, Float>) {
        intensity = params["intensity"] ?: 0f
    }
    
    override fun release() {}
    
    fun update(timeMs: Long) {
        time = timeMs
    }
    
    fun getGrainAmount(): Float = intensity * 0.1f
}
