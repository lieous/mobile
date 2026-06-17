package com.example.firstapp.data.repository

import android.content.Context
import androidx.datastore.preferences.core.*
import com.example.firstapp.domain.model.UserSettings
import com.example.firstapp.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    
    private object Keys {
        val SHOW_BP = booleanPreferencesKey("show_bp")
        val SHOW_GLUCOSE = booleanPreferencesKey("show_glucose")
        val SHOW_NUTRITION = booleanPreferencesKey("show_nutrition")

        
        val IS_HC_LINKED = booleanPreferencesKey("is_hc_linked") 

        val TARGET_STEPS = intPreferencesKey("target_steps")
        val TARGET_WATER = floatPreferencesKey("target_water")
        val TARGET_EATEN = intPreferencesKey("target_eaten")
        val TARGET_BURNED = intPreferencesKey("target_burned")
        val TARGET_PRO = intPreferencesKey("target_pro")
        val TARGET_CARBS = intPreferencesKey("target_carbs")
        val TARGET_FAT = intPreferencesKey("target_fat")
    }

    override val userSettings: Flow<UserSettings> = context.userPrefsDataStore.data.map { prefs ->
        UserSettings(
            showBloodPressure = prefs[Keys.SHOW_BP] ?: true,
            showGlucose = prefs[Keys.SHOW_GLUCOSE] ?: false,
            showNutrition = prefs[Keys.SHOW_NUTRITION] ?: true,

            
            isHealthConnectLinked = prefs[Keys.IS_HC_LINKED] ?: false, 

            targetSteps = prefs[Keys.TARGET_STEPS] ?: 10000,
            targetWaterLiters = prefs[Keys.TARGET_WATER] ?: 2.0f,
            targetCaloriesEaten = prefs[Keys.TARGET_EATEN] ?: 2000,
            targetCaloriesBurned = prefs[Keys.TARGET_BURNED] ?: 500,
            targetProteinGrams = prefs[Keys.TARGET_PRO] ?: 100,
            targetCarbGrams = prefs[Keys.TARGET_CARBS] ?: 200,
            targetFatGrams = prefs[Keys.TARGET_FAT] ?: 70
        )
    }

    override suspend fun setBloodPressureEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.SHOW_BP] = enabled }
    }

    override suspend fun setGlucoseEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.SHOW_GLUCOSE] = enabled }
    }

    override suspend fun setNutritionEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.SHOW_NUTRITION] = enabled }
    }

    
    override suspend fun setHealthConnectLinked(isLinked: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.IS_HC_LINKED] = isLinked }
    }

    override suspend fun updateDailyTargets(
        steps: Int,
        water: Float,
        eaten: Int,
        burned: Int,
        pro: Int,
        carbs: Int,
        fat: Int
    ) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.TARGET_STEPS] = steps
            prefs[Keys.TARGET_WATER] = water
            prefs[Keys.TARGET_EATEN] = eaten
            prefs[Keys.TARGET_BURNED] = burned
            prefs[Keys.TARGET_PRO] = pro
            prefs[Keys.TARGET_CARBS] = carbs
            prefs[Keys.TARGET_FAT] = fat
        }
    }
}