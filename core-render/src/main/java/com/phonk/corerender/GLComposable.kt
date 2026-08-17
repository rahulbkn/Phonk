package com.phonk.corerender

import android.opengl.GLSurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun GLCanvas(
    modifier: Modifier = Modifier,
    renderer: Renderer,
    onSurfaceCreated: (GLSurfaceView) -> Unit = {}
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            GLSurfaceView(context).also { view ->
                view.setEGLContextClientVersion(2)
                view.setRenderer(renderer)
                onSurfaceCreated(view)
            }
        }
    )
}
