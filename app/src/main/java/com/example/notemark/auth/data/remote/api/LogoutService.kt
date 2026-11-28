package com.example.notemark.auth.data.remote.api

interface LogoutService {

    /** Invalidates [refreshToken] on the server. Returns true if the server accepted the logout. */
    suspend fun logout(refreshToken: String): Boolean

}
