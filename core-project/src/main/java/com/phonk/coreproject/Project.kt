package com.phonk.coreproject

data class Project(
    val id: String,
    val name: String,
    val audioTrack: AudioTrack? = null,
    val layers: List<Layer> = emptyList(),
    val effects: List<Effect> = emptyList(),
    val exportSettings: ExportSettings = ExportSettings(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class AudioTrack(
    val id: String,
    val path: String,
    val durationMs: Long
)

data class Layer(
    val id: String,
    val type: LayerType,
    val source: String? = null,
    val transform: Transform = Transform(),
    val opacity: Float = 1f,
    val timing: Timing = Timing(),
    val effects: List<String> = emptyList()
)

enum class LayerType { BACKGROUND, IMAGE, TEXT, STICKER, EFFECT }

data class Transform(
    val x: Float = 0f,
    val y: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotation: Float = 0f
)

data class Timing(
    val startMs: Long = 0,
    val endMs: Long = 0,
    val loop: Boolean = false
)

data class Effect(
    val id: String,
    val type: EffectType,
    val params: Map<String, Float> = emptyMap(),
    val triggers: List<Trigger> = emptyList()
)

enum class EffectType { 
    SHAKE, PULSE_ZOOM, VHS_GRAIN, CHROMATIC_ABERRATION, 
    NEON_GLOW, MOTION_BLUR, FLASH_CUT, SMOKE, GLITCH 
}

data class Trigger(
    val eventType: String,
    val strength: Float = 1f,
    val attackMs: Long = 0,
    val releaseMs: Long = 100
)

data class ExportSettings(
    val width: Int = 1080,
    val height: Int = 1920,
    val fps: Int = 30,
    val videoBitrate: Int = 12_000_000,
    val audioBitrate: Int = 128_000,
    val aspectRatio: AspectRatio = AspectRatio.NINE_SIXTEEN,
    val qualityProfile: QualityProfile = QualityProfile.STANDARD
)

enum class AspectRatio { NINE_SIXTEEN, ONE_ONE, SIXTEEN_NINE }
enum class QualityProfile { DRAFT, STANDARD, HIGH, ARCHIVE }
