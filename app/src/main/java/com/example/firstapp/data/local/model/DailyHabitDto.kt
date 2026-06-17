package com.example.firstapp.data.local.model


data class DailyHabitDto(
    val id: String = "",         
    val name: String,         
    val iconName: String,
    val colorHex: String,
    val isCompleted: Boolean  
)

data class DailySymptomDto(
    val logId: Long,
    val name: String,         
    val iconName: String,
    val severity: Int,
    val time: String?
)