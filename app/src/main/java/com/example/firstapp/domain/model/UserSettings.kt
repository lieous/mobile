package com.example.firstapp.domain.model

data class UserSettings(
    val showBloodPressure: Boolean,
    val showGlucose: Boolean,
    val showNutrition: Boolean,

    
    val targetSteps: Int = 10000,
    val targetWaterLiters: Float = 2.0f,
    val targetCaloriesEaten: Int = 2000,
    val targetCaloriesBurned: Int = 500,
    val targetProteinGrams: Int = 100,
    val targetCarbGrams: Int = 200,
    val targetFatGrams: Int = 70,
    val isHealthConnectLinked: Boolean = false
)