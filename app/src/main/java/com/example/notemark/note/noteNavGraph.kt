package com.example.notemark.note

import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.notemark.AndroidConnectivityObserver
import com.example.notemark.ConnectivityViewModel
import com.example.notemark.note.presentation.screens.ProfileScreen
import com.example.notemark.settings.SettingsScreen
import com.example.notemark.note.presentation.screens.note.CreateNoteScreen
import com.example.notemark.note.presentation.screens.note.DetailsScreen
import com.example.notemark.note.presentation.screens.note.EditNoteScreen
import com.example.notemark.note.presentation.screens.note.HomeScreen
import com.example.notemark.note.presentation.vm.NotesViewModel

internal fun NavGraphBuilder.homeNavGraph(
    navController: NavHostController
) {

    navigation<NoteRoute.Graph>(
        startDestination = NoteRoute.Home
    ) {

        composable<NoteRoute.Home> {
            val context = LocalContext.current
            val connectivityViewModel = viewModel<ConnectivityViewModel> {
                ConnectivityViewModel(
                    connectivityObserver = AndroidConnectivityObserver(
                        context = context
                    )
                )
            }
            val viewModel: NotesViewModel = hiltViewModel()
            val notesList = viewModel.notePagingFlow.collectAsLazyPagingItems()
            val noteUiState = viewModel.createNoteState.collectAsStateWithLifecycle()
            val connectivityState = connectivityViewModel.isConnected.collectAsStateWithLifecycle()
            HomeScreen(
                navController = navController,
                connectivityState = connectivityState,
                notesList = notesList,
                noteUiState = noteUiState
            )
        }

        composable<NoteRoute.Details> {
            val notesViewModel: NotesViewModel = hiltViewModel()
            val notes = notesViewModel.notePagingFlow.collectAsLazyPagingItems()
            val argument = it.toRoute<NoteRoute.Details>()

            DetailsScreen(
                navController = navController,
                noteId = argument.noteId,
                notes = notes
            )
        }
        composable<NoteRoute.EditNote> {
            val argument = it.toRoute<NoteRoute.EditNote>()
            EditNoteScreen(
                navController = navController,
                noteId = argument.noteId,
            )
        }

        composable<NoteRoute.CreateNote> {
            CreateNoteScreen(navController = navController)
        }

        composable<NoteRoute.Profile> {
            ProfileScreen(navController = navController)
        }

        composable<NoteRoute.Settings> {
            SettingsScreen(navController = navController)
        }
    }
}
