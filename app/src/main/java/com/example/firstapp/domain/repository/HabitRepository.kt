package com.example.firstapp.domain.repository

import com.example.firstapp.domain.model.DailyHabit
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun getHabitsForDate(date: String): Flow<List<DailyHabit>>
    suspend fun createHabit(name: String)
    suspend fun toggleHabitLog(habitId: String, date: String, isCompleted: Boolean)

    
    suspend fun updateHabitName(habitId: String, newName: String)
    suspend fun deleteHabit(habitId: String, currentDate: String)
}