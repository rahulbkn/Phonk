package com.phonk.featurelibrary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel = viewModel(),
    onProjectSelected: (com.phonk.coreproject.Project) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.projects.isEmpty()) {
            Text(text = "No projects yet", modifier = Modifier.align(Alignment.Center))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.projects) { project ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProjectSelected(project) }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = project.name)
                        Text(text = "Last modified: ${java.text.SimpleDateFormat.getDateInstance().format(java.util.Date(project.updatedAt))}")
                    }
                }
            }
        }
    }
}
