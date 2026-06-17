package com.example.firstapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.firstapp.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGoal(goal: GoalEntity)

    @Query("SELECT * FROM goals WHERE isSynced = 0")
    suspend fun getUnsyncedGoals(): List<GoalEntity>

    @Query("UPDATE goals SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFromSync(goals: List<GoalEntity>)

    @Query("SELECT * FROM goals WHERE date = :date")
    fun getGoalsForDate(date: String): Flow<List<GoalEntity>>

    @Query("UPDATE goals SET isCompleted = :isCompleted WHERE id = :goalId")
    suspend fun updateGoalCompletion(goalId: String, isCompleted: Boolean)

    @Query("DELETE FROM goals WHERE id = :goalId")
    suspend fun deleteGoalById(goalId: String)

    
    @Query("DELETE FROM goals")
    suspend fun clearGoals()
}