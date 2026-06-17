package com.example.firstapp.domain.model

data class DayMetrics(
    val date: String,
    val steps: Int = 0,
    val waterLiters: Float = 0f,
    val energyKcalConsumed: Int = 0,
    val energyKcalBurned: Int = 0,
    val sleepMinutes: Int = 0,
    val pulseBpm: Int? = null,
    val glucose: Float? = null,
    val systolicBP: Int? = null,
    val diastolicBP: Int? = null,

    val sleepQuality: String? = null, 
    val moodEmotion: String? = null,  

    val proteinGrams: Int = 0,
    val carbGrams: Int = 0,
    val fatGrams: Int = 0,
    val diaryText: String? = null
)