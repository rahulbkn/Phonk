package com.phonk.corerender.effects

import com.phonk.corerender.Effect as RenderEffect

class ShakeEffect : RenderEffect {
    private var intensity: Float = 0f
    
    override fun apply(params: Map<String, Float>) {
        intensity = params["intensity"] ?: 1f
    }
    
    override fun release() {}
    
    fun getOffset(timeMs: Long): Pair<Float, Float> {
        val shake = intensity * 0.02f * kotlin.math.sin(timeMs / 50.0).toFloat()
        return Pair(shake, shake * 0.5f)
    }
}
