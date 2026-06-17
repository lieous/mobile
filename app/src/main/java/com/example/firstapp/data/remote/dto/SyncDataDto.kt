package com.example.firstapp.data.remote.dto

data class SyncDataDto(
    val lastSyncTimestamp: Long = 0,
    val profile: Map<String, Any>? = null,
    val settings: Map<String, Any>? = null,

    val metrics: List<DayMetricDto>? = null,
    val goals: List<GoalDto>? = null,

    val habitsDict: List<HabitDictDto>? = null,
    val habitLogs: List<HabitLogDto>? = null,

    
    val symptomDict: List<SymptomDictDto>? = null,
    val moodDict: List<MoodDictDto>? = null,

    val symptomLogs: List<SymptomLogDto>? = null
) {
    data class DayMetricDto(
        val id: String,
        val date: String,
        val steps: Int,
        val waterLiters: Float,
        val energyKcalConsumed: Int,
        val energyKcalBurned: Int,
        val sleepMinutes: Int,
        val proteinGrams: Int,
        val carbGrams: Int,
        val fatGrams: Int,
        val glucose: Float?,
        val systolicBp: Int?,
        val diastolicBp: Int?,
        val sleepQuality: String?,
        val moodEmotion: String?,
        val diaryText: String?,
        val updatedAt: Long,
        val deletedAt: Long? = null
    )

    data class GoalDto(
        val id: String,
        val title: String,
        val date: String,
        val time: String?,
        val isCompleted: Boolean,
        val updatedAt: Long,
        val deletedAt: Long? = null
    )

    data class HabitDictDto(
        val id: String,
        val name: String,
        val iconName: String,
        val colorHex: String,
        val isActive: Boolean,
        val updatedAt: Long
    )

    data class HabitLogDto(
        val habitId: String,
        val date: String,
        val isCompleted: Boolean,
        val updatedAt: Long
    )

    data class SymptomDictDto(
        val id: Long,
        val name: String,
        val iconName: String,
        val isActive: Boolean,
        val updatedAt: Long
    )

    data class MoodDictDto(
        val id: String,
        val name: String,
        val iconName: String,
        val isActive: Boolean,
        val updatedAt: Long
    )

    data class SymptomLogDto(
        val id: String,
        val symptomId: Long,
        val date: String,
        val isActive: Boolean, 
        val updatedAt: Long
    )
}