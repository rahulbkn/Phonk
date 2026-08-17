package com.phonk.featureeditor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EditorScreen(
    projectId: String? = null,
    viewModel: EditorViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent(),
        onResult = { uri -> if (uri != null) viewModel.importAudio(uri) }
    )

    LaunchedEffect(projectId) {
        if (!projectId.isNullOrBlank()) {
            viewModel.loadProject(projectId)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = state.project?.name ?: "Untitled Project")
                state.importedFileName?.let { fileName ->
                    Text(text = "Imported: $fileName")
                }
                state.error?.let { error ->
                    Text(text = "Error: $error")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { launcher.launch("audio/*") }) {
                        androidx.compose.material3.Text("Import Audio")
                    }
                    Button(onClick = { if (state.isPlaying) viewModel.pause() else viewModel.play() }) {
                        androidx.compose.material3.Text(if (state.isPlaying) "Pause" else "Play")
                    }
                }
            }

            PreviewCanvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                beatStrength = state.beatStrength,
                audioPlayer = viewModel.audioPlayer
            )

            androidx.compose.material3.LinearProgressIndicator(
                progress = if (state.durationMs > 0) state.currentTimeMs.toFloat() / state.durationMs else 0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }
}