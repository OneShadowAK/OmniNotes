package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.NoteType
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TrashScreen
import com.example.ui.theme.OmniNotesTheme
import com.example.viewmodel.EditorViewModel
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private val editorViewModel: EditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

            OmniNotesTheme(
                themeId = uiState.settings.themeId,
                appearanceMode = uiState.settings.appearanceMode
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    OmniNotesApp(
                        mainViewModel = mainViewModel,
                        editorViewModel = editorViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun OmniNotesApp(
    mainViewModel: MainViewModel,
    editorViewModel: EditorViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                viewModel = mainViewModel,
                onNavigateToEditor = { noteId, noteType ->
                    val typeArg = noteType?.name ?: "STANDARD"
                    navController.navigate("editor/$noteId?type=$typeArg")
                },
                onNavigateToSearch = { navController.navigate("search") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToTrash = { navController.navigate("trash") },
                onNavigateToArchive = { navController.navigate("archive") },
                onNavigateToProfile = { navController.navigate("profile") }
            )
        }

        composable(
            route = "editor/{noteId}?type={type}",
            arguments = listOf(
                navArgument("noteId") { type = NavType.StringType },
                navArgument("type") {
                    type = NavType.StringType
                    defaultValue = "STANDARD"
                }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            val typeStr = backStackEntry.arguments?.getString("type")
            val initialType = try {
                NoteType.valueOf(typeStr ?: "STANDARD")
            } catch (e: Exception) {
                NoteType.STANDARD
            }

            EditorScreen(
                viewModel = editorViewModel,
                noteId = noteId,
                initialType = initialType,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToNewNote = { newNoteId ->
                    navController.navigate("editor/$newNoteId?type=AI_ASSISTED") {
                        popUpTo("home")
                    }
                }
            )
        }

        composable("search") {
            SearchScreen(
                viewModel = mainViewModel,
                onNavigateToEditor = { noteId, noteType ->
                    val typeArg = noteType?.name ?: "STANDARD"
                    navController.navigate("editor/$noteId?type=$typeArg")
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToProfile = { navController.navigate("profile") }
            )
        }

        composable("profile") {
            ProfileScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("trash") {
            TrashScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("archive") {
            ArchiveScreen(
                viewModel = mainViewModel,
                onNavigateToEditor = { noteId, noteType ->
                    val typeArg = noteType?.name ?: "STANDARD"
                    navController.navigate("editor/$noteId?type=$typeArg")
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
