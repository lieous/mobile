package com.example.firstapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.firstapp.data.local.entity.HabitEntity
import com.example.firstapp.data.local.entity.HabitLogEntity
import com.example.firstapp.data.local.model.DailyHabitDto
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLogEntity)

    @Query("""
        SELECT h.id, h.name, h.iconName, h.colorHex, 
               COALESCE(l.isCompleted, 0) as isCompleted 
        FROM habits_dict h 
        LEFT JOIN habit_logs l ON h.id = l.habitId AND l.date = :date 
        WHERE h.isActive = 1 OR l.isCompleted = 1
    """)
    fun getHabitsForDate(date: String): Flow<List<DailyHabitDto>>

    @Query("UPDATE habits_dict SET name = :newName WHERE id = :id")
    suspend fun updateHabitName(id: String, newName: String)

    @Query("UPDATE habits_dict SET isActive = 0 WHERE id = :id")
    suspend fun deleteHabitSoft(id: String)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND date = :date")
    suspend fun deleteHabitLog(habitId: String, date: String)

    
    @Query("SELECT * FROM habits_dict WHERE isSynced = 0")
    suspend fun getUnsyncedHabits(): List<HabitEntity>

    @Query("SELECT * FROM habit_logs WHERE isSynced = 0")
    suspend fun getUnsyncedHabitLogs(): List<HabitLogEntity>

    @Query("UPDATE habits_dict SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markHabitsAsSynced(ids: List<String>)

    @Query("UPDATE habit_logs SET isSynced = 1 WHERE isSynced = 0")
    suspend fun markLogsAsSynced()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHabitLog(log: HabitLogEntity)

    
    @Query("DELETE FROM habits_dict")
    suspend fun clearHabits()

    @Query("DELETE FROM habit_logs")
    suspend fun clearHabitLogs()
}