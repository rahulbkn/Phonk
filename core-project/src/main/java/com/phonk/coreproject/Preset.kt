package com.phonk.coreproject

import com.google.gson.Gson

data class Preset(
    val schemaVersion: Int = 1,
    val id: String,
    val name: String,
    val author: String? = null,
    val description: String? = null,
    val category: String? = null,
    val tags: List<String> = emptyList(),
    val defaultAspectRatio: String = "9:16",
    val defaultQualityProfile: String = "standard",
    val thumbnail: String? = null,
    val colors: Colors = Colors(),
    val audioMapping: AudioMapping = AudioMapping(),
    val beatSync: BeatSync = BeatSync(),
    val effects: List<EffectConfig> = emptyList(),
    val camera: Camera = Camera(),
    val overlays: Overlays = Overlays(),
    val exportHints: ExportHints = ExportHints()
)

data class Colors(
    val background: String = "#050508",
    val primary: String = "#ff2d55",
    val secondary: String = "#7a5cff",
    val accent: String = "#00d4ff"
)

data class AudioMapping(
    val subBass: ReactiveParams = ReactiveParams(),
    val bass: ReactiveParams = ReactiveParams(),
    val kick: ReactiveParams = ReactiveParams(),
    val snare: ReactiveParams = ReactiveParams(),
    val hihat: ReactiveParams = ReactiveParams(),
    val vocal: ReactiveParams = ReactiveParams()
)

data class ReactiveParams(
    val flashStrength: Float = 0f,
    val zoomStrength: Float = 0f,
    val glowStrength: Float = 0f,
    val shakeStrength: Float = 0f,
    val distortionStrength: Float = 0f,
    val pulseStrength: Float = 0f,
    val impactStrength: Float = 0f,
    val chromaticStrength: Float = 0f,
    val grainStrength: Float = 0f,
    val flickerStrength: Float = 0f,
    val glitchStrength: Float = 0f,
    val motionStrength: Float = 0f,
    val waveStrength: Float = 0f
)

data class BeatSync(
    val enabled: Boolean = true,
    val sensitivity: Float = 0.5f,
    val attack: Float = 0.1f,
    val release: Float = 0.3f,
    val smoothing: Float = 0.2f
)

data class EffectConfig(
    val type: String,
    val enabled: Boolean = true,
    val strength: Float? = null,
    val speed: Float? = null,
    val opacity: Float? = null,
    val amount: Float? = null,
    val decay: Float? = null,
    val scale: Float? = null,
    val smoothing: Float? = null,
    val intensity: Float? = null,
    val threshold: Float? = null,
    val radius: Float? = null,
    val angle: Float? = null,
    val offset: Float? = null,
    val blendMode: String? = null,
    val color: String? = null,
    val frequency: Float? = null,
    val amplitude: Float? = null,
    val duration: Float? = null
)

data class Camera(
    val zoom: Float = 0f,
    val shake: Float = 0f,
    val rotation: Float = 0f,
    val motionBlur: Float = 0f,
    val chromaticAberration: Float = 0f
)

data class Overlays(
    val vignette: Float = 0f,
    val grain: Float = 0f,
    val scanlines: Float = 0f,
    val dust: Float = 0f,
    val lightLeaks: Float = 0f
)

data class ExportHints(
    val fps: Int = 30,
    val bitrate: Int = 12_000_000,
    val width: Int = 1080,
    val height: Int = 1920
)

class PresetLoader(private val gson: Gson = Gson()) {
    fun loadFromJson(json: String): Preset? {
        return gson.fromJson(json, Preset::class.java)
    }

    fun loadFromAssets(path: String): Preset {
        throw UnsupportedOperationException("Asset loading is not yet implemented")
    }
}