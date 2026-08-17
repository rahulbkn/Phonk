package com.phonk.featureeditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.phonk.coreaudio.AudioPlayer
import com.phonk.corerender.GLCanvas
import com.phonk.corerender.RendererImpl

@Composable
fun PreviewCanvas(
    modifier: Modifier = Modifier,
    beatStrength: Float = 0f,
    audioPlayer: AudioPlayer? = null
) {
    val renderer = remember { RendererImpl() }

    (renderer as? RendererImpl)?.setBeatStrength(beatStrength)

    GLCanvas(modifier = modifier, renderer = renderer)
}
