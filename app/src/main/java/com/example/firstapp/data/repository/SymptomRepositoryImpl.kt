package com.example.firstapp.data.repository

import com.example.firstapp.data.local.dao.SymptomDao
import com.example.firstapp.data.local.entity.SymptomLogEntity
import com.example.firstapp.data.mapper.toDomain
import com.example.firstapp.domain.model.Symptom
import com.example.firstapp.domain.repository.SymptomRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SymptomRepositoryImpl(
    private val dao: SymptomDao
) : SymptomRepository {

    override fun getAllSymptomsDict(): Flow<List<Symptom>> {
        return dao.getActiveSymptomsDict().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getActiveSymptomIdsForDate(date: String): Flow<List<Long>> {
        return dao.getActiveSymptomLogsForDate(date).map { list ->
            list.map { it.symptomId }
        }
    }

    override suspend fun toggleSymptomLog(symptomId: Long, date: String, isCurrentlyActive: Boolean) {
        if (isCurrentlyActive) {
            
            
            dao.softDeleteSymptomLog(date = date, symptomId = symptomId)
        } else {
            
            dao.insertSymptomLog(
                SymptomLogEntity(
                    symptomId = symptomId,
                    date = date,
                    isActive = true, 
                    isSynced = false 
                )
            )
        }
    }

    override fun getSymptomLogsForPeriod(startDate: String, endDate: String): Flow<List<SymptomLogEntity>> {
        return dao.getSymptomLogsForPeriod(startDate, endDate)
    }
}