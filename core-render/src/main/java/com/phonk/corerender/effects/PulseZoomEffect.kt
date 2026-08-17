package com.phonk.corerender.effects

import com.phonk.corerender.Effect as RenderEffect

class PulseZoomEffect : RenderEffect {
    private var intensity: Float = 1f
    
    override fun apply(params: Map<String, Float>) {
        intensity = params["intensity"] ?: 1f
    }
    
    override fun release() {}
    
    fun getScale(timeMs: Long, beatStrength: Float): Float {
        val pulse = 1f + intensity * beatStrength * 0.1f
        return pulse
    }
}
