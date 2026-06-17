package com.example.firstapp.data.repository

import com.example.firstapp.data.local.dao.GoalDao
import com.example.firstapp.data.mapper.toDomain
import com.example.firstapp.data.mapper.toEntity
import com.example.firstapp.domain.model.Goal
import com.example.firstapp.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GoalRepositoryImpl(
    private val dao: GoalDao
) : GoalRepository {

    override fun getGoalsForDate(date: String): Flow<List<Goal>> {
        return dao.getGoalsForDate(date).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveGoal(goal: Goal) {
        
        
        dao.saveGoal(goal.toEntity())
    }

    override suspend fun toggleGoalCompletion(goalId: String, isCompleted: Boolean) {
        dao.updateGoalCompletion(goalId, isCompleted)
    }

    
    override suspend fun deleteGoal(goalId: String) {
        dao.deleteGoalById(goalId)
    }
}