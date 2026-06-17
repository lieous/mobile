package com.example.firstapp.data.remote.dto

data class AuthRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val userId: String
)
data class GoogleAuthRequest(val idToken: String)