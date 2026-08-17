package com.phonk

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.phonk.coreui.PhonkTheme
import com.phonk.featureeditor.EditorScreen
import com.phonk.featureexport.ExportScreen
import com.phonk.featurelibrary.LibraryScreen
import com.phonk.featuresettings.SettingsScreen

@Composable
fun PhonkNavHost() {
    PhonkTheme {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "editor") {
            composable(
                route = "editor?projectId={projectId}",
                arguments = listOf(navArgument("projectId") { type = NavType.StringType; defaultValue = "" })
            ) { backStackEntry ->
                val projectId = backStackEntry.arguments?.getString("projectId")
                EditorScreen(projectId = projectId)
            }
            composable("library") {
                LibraryScreen(onProjectSelected = { project ->
                    navController.navigate("editor?projectId=${project.id}")
                })
            }
            composable("export") { ExportScreen() }
            composable("settings") { SettingsScreen() }
        }
    }
}
