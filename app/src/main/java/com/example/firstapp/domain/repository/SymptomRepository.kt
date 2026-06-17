package com.example.firstapp.domain.repository

import com.example.firstapp.data.local.entity.SymptomLogEntity
import com.example.firstapp.domain.model.Symptom
import kotlinx.coroutines.flow.Flow

interface SymptomRepository {
    fun getSymptomLogsForPeriod(startDate: String, endDate: String): Flow<List<SymptomLogEntity>>

    fun getAllSymptomsDict(): Flow<List<Symptom>>
    fun getActiveSymptomIdsForDate(date: String): Flow<List<Long>>
    suspend fun toggleSymptomLog(symptomId: Long, date: String, isCurrentlyActive: Boolean)
}