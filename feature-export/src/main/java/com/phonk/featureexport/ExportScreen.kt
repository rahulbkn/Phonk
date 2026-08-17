package com.phonk.featureexport

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ExportScreen(viewModel: ExportViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Export Video")

        Spacer(modifier = Modifier.height(16.dp))

        val project = state.project
        if (project == null) {
            Text(text = "No project to export")
        } else if (state.isExporting) {
            LinearProgressIndicator(progress = state.progress, modifier = Modifier.fillMaxWidth())
            Text(text = "Exporting... ${(state.progress * 100).toInt()}%")
            Button(onClick = { viewModel.cancelExport() }) {
                Text("Cancel")
            }
        } else {
            Button(onClick = { viewModel.startExport(project) }) {
                Text("Start Export")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        state.outputPath?.let { path ->
            Text(text = "Saved to: $path")
        }

        state.error?.let { error ->
            Text(text = "Error: $error")
        }
    }
}
