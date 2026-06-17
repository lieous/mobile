package com.example.firstapp.data.repository

import com.example.firstapp.data.local.dao.HabitDao
import com.example.firstapp.data.local.entity.HabitEntity
import com.example.firstapp.data.local.entity.HabitLogEntity
import com.example.firstapp.data.mapper.toDomain
import com.example.firstapp.domain.model.DailyHabit
import com.example.firstapp.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepositoryImpl(
    private val dao: HabitDao
) : HabitRepository {

    override fun getHabitsForDate(date: String): Flow<List<DailyHabit>> {
        return dao.getHabitsForDate(date).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun createHabit(name: String) {
        val newHabit = HabitEntity(
            name = name,
            iconName = "MedicalServices",
            colorHex = "#CA8A04"
            
        )
        dao.insertHabit(newHabit)
    }

    override suspend fun toggleHabitLog(habitId: String, date: String, isCompleted: Boolean) {
        val log = HabitLogEntity(
            habitId = habitId,
            date = date,
            isCompleted = isCompleted
        )
        dao.insertHabitLog(log)
    }

    
    override suspend fun updateHabitName(habitId: String, newName: String) {
        dao.updateHabitName(habitId, newName)
    }

    override suspend fun deleteHabit(habitId: String, currentDate: String) {
        
        dao.deleteHabitSoft(habitId)
        
        dao.deleteHabitLog(habitId, currentDate)
    }
}