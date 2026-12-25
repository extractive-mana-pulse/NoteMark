package com.example.notemark.auth

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.notemark.auth.presentation.landing.screens.LandingScreen
import com.example.notemark.auth.presentation.login.LoginScreenRoot
import com.example.notemark.auth.presentation.registration.RegistrationScreenRoot
import com.example.notemark.note.NoteRoute

internal fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
) {
    navigation<AuthRoute.Graph>(
        startDestination = AuthRoute.Landing
    ) {
        composable<AuthRoute.Landing> {
            LandingScreen(
                navController = navController,
            )
        }
        composable<AuthRoute.LogIn> {
            LoginScreenRoot(
                onLoginSuccess = {
                    navController.navigate(NoteRoute.Home) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate(AuthRoute.Registration) {
                        popUpTo(AuthRoute.LogIn) {
                            inclusive = true
                        }
                    }
                },
            )
        }
        composable<AuthRoute.Registration> {
            RegistrationScreenRoot(
                onCreateSuccess = {
                    navController.navigate(NoteRoute.Home) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                },
                onLoginClick = {
                    navController.navigate(AuthRoute.LogIn) {
                        popUpTo(AuthRoute.Registration) {
                            inclusive = true
                        }
                    }

                },
            )
        }
    }
}