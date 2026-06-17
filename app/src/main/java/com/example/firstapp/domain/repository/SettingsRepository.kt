package com.example.firstapp.domain.repository

import com.example.firstapp.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val userSettings: Flow<UserSettings>
    suspend fun setBloodPressureEnabled(enabled: Boolean)
    suspend fun setGlucoseEnabled(enabled: Boolean)
    suspend fun setNutritionEnabled(enabled: Boolean)

    suspend fun updateDailyTargets(
        steps: Int, water: Float, eaten: Int, burned: Int,
        pro: Int, carbs: Int, fat: Int
    )
    suspend fun setHealthConnectLinked(isLinked: Boolean)
}