package com.example.firstapp.domain.repository

import com.example.firstapp.domain.model.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    
    fun getGoalsForDate(date: String): Flow<List<Goal>>

    suspend fun saveGoal(goal: Goal)

    
    suspend fun toggleGoalCompletion(goalId: String, isCompleted: Boolean)
    suspend fun deleteGoal(goalId: String)
}