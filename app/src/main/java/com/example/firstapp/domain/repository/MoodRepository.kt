package com.example.firstapp.domain.repository

import com.example.firstapp.domain.model.Mood
import kotlinx.coroutines.flow.Flow

interface MoodRepository {
    fun getActiveMoods(): Flow<List<Mood>>
}