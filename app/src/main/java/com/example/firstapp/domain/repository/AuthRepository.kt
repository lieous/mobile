package com.example.firstapp.domain.repository

import com.example.firstapp.data.remote.dto.AuthResponse
import retrofit2.Response

interface AuthRepository {
    
    suspend fun login(email: String, password: String): Result<AuthResponse>
    suspend fun register(email: String, password: String): Result<AuthResponse>

    
    suspend fun getToken(): String?
    suspend fun saveToken(token: String)

    suspend fun getLastSyncTimestamp(): Long
    suspend fun saveLastSyncTimestamp(timestamp: Long)

    suspend fun logout()

    suspend fun getUserId(): String?
    suspend fun saveUserId(userId: String)
    suspend fun loginWithGoogle(idToken: String): Result<AuthResponse>

}