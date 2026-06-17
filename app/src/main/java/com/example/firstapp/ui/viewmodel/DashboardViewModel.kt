package com.example.firstapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstapp.domain.model.DailyHabit
import com.example.firstapp.domain.model.DayMetrics
import com.example.firstapp.domain.model.UserProfile 
import com.example.firstapp.domain.repository.HabitRepository
import com.example.firstapp.domain.repository.MetricsRepository
import com.example.firstapp.domain.repository.SettingsRepository
import com.example.firstapp.domain.repository.ProfileRepository 
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class DashboardViewModel(
    private val metricsRepository: MetricsRepository,
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = profileRepository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = UserProfile(name = "", age = "", gender = "", weight = "", height = "", avatarUri = null)
        )

    private val _selectedDate = MutableStateFlow(LocalDate.now().toString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _uiState = MutableStateFlow(DayMetrics(date = _selectedDate.value))
    val uiState: StateFlow<DayMetrics> = _uiState.asStateFlow()

    private val _habits = MutableStateFlow<List<DailyHabit>>(emptyList())
    val habits: StateFlow<List<DailyHabit>> = _habits.asStateFlow()

    val showBloodPressure = settingsRepository.userSettings
        .map { it.showBloodPressure }
        .stateIn(viewModelScope, SharingStarted.Lazily, true)

    val showGlucose = settingsRepository.userSettings
        .map { it.showGlucose }
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    val showNutrition = settingsRepository.userSettings
        .map { it.showNutrition }
        .stateIn(viewModelScope, SharingStarted.Lazily, true)

    private var metricsJob: Job? = null
    private var habitsJob: Job? = null

    init {
        loadDataForDate(_selectedDate.value)
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
        loadDataForDate(date)
    }

    private fun loadDataForDate(date: String) {
        metricsJob?.cancel()
        habitsJob?.cancel()

        metricsJob = viewModelScope.launch {
            metricsRepository.getMetricsForDate(date).collectLatest { metricsFromDb ->
                _uiState.value = metricsFromDb ?: DayMetrics(date = date)
            }
        }

        habitsJob = viewModelScope.launch {
            habitRepository.getHabitsForDate(date).collectLatest { habitsFromDb ->
                _habits.value = habitsFromDb
            }
        }
    }

    fun addNewHabit(name: String) = viewModelScope.launch { habitRepository.createHabit(name) }

    fun toggleHabit(habitId: String, isCompleted: Boolean) = viewModelScope.launch {
        habitRepository.toggleHabitLog(habitId, _selectedDate.value, !isCompleted)
    }

    fun addSteps(amount: Int) = viewModelScope.launch {
        val updated = _uiState.value.copy(steps = _uiState.value.steps + amount)
        metricsRepository.saveMetrics(updated)
    }

    fun addWater(amountLiters: Float) = viewModelScope.launch {
        val updated = _uiState.value.copy(waterLiters = _uiState.value.waterLiters + amountLiters)
        metricsRepository.saveMetrics(updated)
    }

    fun addCalories(amount: Int) = viewModelScope.launch {
        val updated = _uiState.value.copy(energyKcalConsumed = _uiState.value.energyKcalConsumed + amount)
        metricsRepository.saveMetrics(updated)
    }

    fun addBurnedCalories(amount: Int) = viewModelScope.launch {
        val updated = _uiState.value.copy(energyKcalBurned = _uiState.value.energyKcalBurned + amount)
        metricsRepository.saveMetrics(updated)
    }

    fun setSleepQuality(quality: String) = viewModelScope.launch {
        metricsRepository.saveMetrics(_uiState.value.copy(sleepQuality = quality))
    }

    fun setSleep(hours: Float) = viewModelScope.launch {
        metricsRepository.saveMetrics(_uiState.value.copy(sleepMinutes = (hours * 60).toInt()))
    }

    fun setGlucose(value: Float) = viewModelScope.launch {
        metricsRepository.saveMetrics(_uiState.value.copy(glucose = value))
    }

    fun setBloodPressure(systolic: Int, diastolic: Int) = viewModelScope.launch {
        metricsRepository.saveMetrics(_uiState.value.copy(systolicBP = systolic, diastolicBP = diastolic))
    }

    fun updateNutrition(eaten: Int, burned: Int, protein: Int, fat: Int, carbs: Int) = viewModelScope.launch {
        val updated = _uiState.value.copy(
            energyKcalConsumed = eaten,
            energyKcalBurned = burned,
            proteinGrams = protein,
            fatGrams = fat,
            carbGrams = carbs
        )
        metricsRepository.saveMetrics(updated)
    }

    fun updateHabitName(habitId: String, newName: String) = viewModelScope.launch {
        habitRepository.updateHabitName(habitId, newName)
    }

    fun deleteHabit(habitId: String) = viewModelScope.launch {
        habitRepository.deleteHabit(habitId, _selectedDate.value)
    }

    val isHealthConnectLinked = settingsRepository.userSettings
        .map { it.isHealthConnectLinked }
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    
    fun updateFromHealthConnect(hcData: com.example.firstapp.data.health.HealthDataDto) = viewModelScope.launch {
        
        if (_selectedDate.value == LocalDate.now().toString()) {
            val current = _uiState.value
            val updated = current.copy(
                steps = hcData.steps.toInt(),
                energyKcalConsumed = hcData.calories.toInt(),
                proteinGrams = hcData.protein.toInt(),
                fatGrams = hcData.fat.toInt(),
                carbGrams = hcData.carbs.toInt(),
                sleepMinutes = hcData.sleepMinutes.toInt()
                
            )
            metricsRepository.saveMetrics(updated)
        }
    }
} 