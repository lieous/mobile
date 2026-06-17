package com.example.firstapp.domain.repository

import com.example.firstapp.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    val userProfile: Flow<UserProfile>
    suspend fun saveProfile(profile: UserProfile)
    suspend fun saveAvatar(uri: String)
}