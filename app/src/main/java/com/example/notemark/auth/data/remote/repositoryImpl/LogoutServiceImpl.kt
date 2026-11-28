package com.example.notemark.auth.data.remote.repositoryImpl

import com.example.notemark.auth.data.remote.api.LogoutService
import com.example.notemark.core.HttpRoutes
import com.example.notemark.core.factory.AccessTokenRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class LogoutServiceImpl(
    private val client: HttpClient
): LogoutService {

    // POST /api/auth/logout {"refreshToken": "..."} -> 200 with no body.
    override suspend fun logout(refreshToken: String): Boolean {
        return try {
            val response = client.post(
                urlString = HttpRoutes.LOGOUT
            ){
                contentType(ContentType.Application.Json)
                header("X-User-Email", HttpRoutes.EMAIL)
                setBody(AccessTokenRequest(refreshToken = refreshToken))
            }
            response.status.isSuccess()
        } catch (e: Exception){
            false
        }
    }
}
