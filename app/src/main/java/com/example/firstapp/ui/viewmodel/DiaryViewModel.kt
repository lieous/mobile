package com.example.firstapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstapp.domain.model.DayMetrics
import com.example.firstapp.domain.model.Mood
import com.example.firstapp.domain.model.Symptom
import com.example.firstapp.domain.repository.MetricsRepository
import com.example.firstapp.domain.repository.MoodRepository
import com.example.firstapp.domain.repository.SymptomRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

class DiaryViewModel(
    private val metricsRepository: MetricsRepository,
    private val symptomRepository: SymptomRepository,
    private val moodRepository: MoodRepository 
) : ViewModel() {

    private var currentDate: String = LocalDate.now().toString()

    private val _uiState = MutableStateFlow(DayMetrics(date = currentDate))
    val uiState: StateFlow<DayMetrics> = _uiState.asStateFlow()

    
    private val _availableMoods = MutableStateFlow<List<Mood>>(emptyList())
    val availableMoods: StateFlow<List<Mood>> = _availableMoods.asStateFlow()

    private val _allSymptoms = MutableStateFlow<List<Symptom>>(emptyList())
    val allSymptoms: StateFlow<List<Symptom>> = _allSymptoms.asStateFlow()

    private val _activeSymptomIds = MutableStateFlow<List<Long>>(emptyList())
    val activeSymptomIds: StateFlow<List<Long>> = _activeSymptomIds.asStateFlow()

    private val _monthMetrics = MutableStateFlow<List<DayMetrics>>(emptyList())
    val monthMetrics: StateFlow<List<DayMetrics>> = _monthMetrics.asStateFlow()

    private var dataJob: Job? = null

    init {
        
        
        viewModelScope.launch {
            launch {
                moodRepository.getActiveMoods().collectLatest { moods ->
                    _availableMoods.value = moods
                }
            }
            launch {
                symptomRepository.getAllSymptomsDict().collectLatest { dict ->
                    
                    _allSymptoms.value = dict
                }
            }
        }
    }

    fun loadDate(date: String) {
        currentDate = date
        dataJob?.cancel()

        dataJob = viewModelScope.launch {
            launch {
                metricsRepository.getMetricsForDate(date).collectLatest { metrics ->
                    _uiState.value = metrics ?: DayMetrics(date = date)
                }
            }
            launch {
                symptomRepository.getActiveSymptomIdsForDate(date).collectLatest { ids ->
                    _activeSymptomIds.value = ids
                }
            }
        }
    }

    fun saveDiaryText(text: String) {
        val current = _uiState.value
        viewModelScope.launch {
            metricsRepository.saveMetrics(current.copy(diaryText = text))
        }
    }

    fun setMood(moodId: String) {
        val current = _uiState.value
        viewModelScope.launch {
            
            metricsRepository.saveMetrics(current.copy(moodEmotion = moodId))
        }
    }

    fun toggleSymptom(symptomId: Long) {
        val isAlreadyActive = _activeSymptomIds.value.contains(symptomId)
        viewModelScope.launch {
            symptomRepository.toggleSymptomLog(symptomId, currentDate, isAlreadyActive)
        }
    }

    fun loadMonth(yearMonth: String) {
        viewModelScope.launch {
            metricsRepository.getMetricsForMonth("$yearMonth-%").collectLatest { metrics ->
                _monthMetrics.value = metrics
            }
        }
    }
}