package com.example.firstapp.data.repository

import com.example.firstapp.data.local.dao.DayMetricsDao
import com.example.firstapp.data.mapper.toDomain
import com.example.firstapp.data.mapper.toEntity
import com.example.firstapp.data.remote.api.BackendApi 
import com.example.firstapp.data.remote.dto.WeeklySummaryDto
import com.example.firstapp.domain.model.DayMetrics
import com.example.firstapp.domain.repository.MetricsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MetricsRepositoryImpl(
    private val backendApi: BackendApi, 
    private val dao: DayMetricsDao
) : MetricsRepository {

    override fun getMetricsForDate(date: String): Flow<DayMetrics?> {
        return dao.getMetricsForDate(date).map { it?.toDomain() }
    }

    override fun getMetricsForMonth(monthPrefix: String): Flow<List<DayMetrics>> {
        return dao.getMetricsForMonth(monthPrefix).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveMetrics(metrics: DayMetrics) {
        dao.saveDayMetrics(metrics.toEntity())
    }

    override fun getMetricsForPeriod(startDate: String, endDate: String): Flow<List<DayMetrics>> {
        return dao.getMetricsForPeriod(startDate, endDate).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getWeeklyAiInsight(endDateStr: String): Result<WeeklySummaryDto> {
        return try {
            val response = backendApi.getWeeklySummary(endDateStr)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!) 
            } else {
                Result.failure(Exception("Ошибка сервера: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}