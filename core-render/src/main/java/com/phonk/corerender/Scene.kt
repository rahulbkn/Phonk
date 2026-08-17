package com.phonk.corerender

import com.phonk.coreproject.Layer
import com.phonk.coreproject.Project

data class Scene(
    val project: Project,
    val layers: List<SceneLayer> = emptyList(),
    val effects: List<Effect> = emptyList()
)

data class SceneLayer(
    val layer: Layer,
    val textureId: Int = 0,
    val visible: Boolean = true
)
