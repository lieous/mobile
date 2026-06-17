package com.example.firstapp.domain.model

data class UserProfile(
    val name: String,
    val age: String,
    val gender: String,
    val weight: String,
    val height: String,
    val avatarUri: String?
)