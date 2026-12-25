package com.example.notemark.auth

import kotlinx.serialization.Serializable

sealed interface AuthRoute {
    @Serializable
    data object Graph : AuthRoute
    @Serializable
    data object Landing : AuthRoute
    @Serializable
    data object LogIn : AuthRoute
    @Serializable
    data object Registration : AuthRoute
}