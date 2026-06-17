package com.example.firstapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "day_metrics")
data class DayMetricsEntity(
    @PrimaryKey
    val date: String, 

    
    val steps: Int = 0,
    val waterLiters: Float = 0f,
    val energyKcalConsumed: Int = 0,
    val energyKcalBurned: Int = 0,
    val sleepMinutes: Int = 0,

    val proteinGrams: Int = 0,
    val carbGrams: Int = 0,
    val fatGrams: Int = 0,

    
    val glucose: Float? = null,
    val systolicBP: Int? = null,
    val diastolicBP: Int? = null,

    val sleepQuality: String? = null, 
    val moodEmotion: String? = null,  
    val diaryText: String? = null,    

    
    val isSynced: Boolean = false,   
    val updatedAt: Long = System.currentTimeMillis() 
)