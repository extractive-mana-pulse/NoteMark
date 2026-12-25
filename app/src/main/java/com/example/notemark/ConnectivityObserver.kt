package com.example.notemark

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

interface ConnectivityObserver {
    fun isConnected(): Flow<Boolean>

    suspend fun getCurrentNetworkState(): Boolean {
        return withTimeoutOrNull(1000.milliseconds) {
            isConnected().first()
        } ?: false
    }
}