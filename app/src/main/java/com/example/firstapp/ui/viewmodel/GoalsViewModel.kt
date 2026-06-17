package com.example.firstapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstapp.domain.model.Goal
import com.example.firstapp.domain.repository.GoalRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class GoalsViewModel(
    private val repository: GoalRepository
) : ViewModel() {

    
    private val _selectedDate = MutableStateFlow(LocalDate.now().toString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    
    @OptIn(ExperimentalCoroutinesApi::class)
    val dailyGoals = _selectedDate.flatMapLatest { date ->
        repository.getGoalsForDate(date)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = emptyList()
    )

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun addDailyGoal(title: String, time: String?, date: String = _selectedDate.value) {
        viewModelScope.launch {
            val goal = Goal(
                title = title,
                date = date,
                time = time?.takeIf { it.isNotBlank() },
                isCompleted = false
            )
            repository.saveGoal(goal)
        }
    }

    fun toggleDailyGoal(goal: Goal) {
        viewModelScope.launch {
            repository.toggleGoalCompletion(goal.id, !goal.isCompleted)
        }
    }

    fun updateGoal(goal: Goal) {
        viewModelScope.launch {
            repository.saveGoal(goal) 
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteGoal(goalId) 
        }
    }
}