package com.example.firstapp.domain.repository

import com.example.firstapp.data.remote.dto.WeeklySummaryDto
import com.example.firstapp.domain.model.DayMetrics
import kotlinx.coroutines.flow.Flow

interface MetricsRepository {
    fun getMetricsForDate(date: String): Flow<DayMetrics?>
    fun getMetricsForMonth(monthPrefix: String): Flow<List<DayMetrics>>
    suspend fun saveMetrics(metrics: DayMetrics)
    fun getMetricsForPeriod(startDate: String, endDate: String): Flow<List<DayMetrics>>

    suspend fun getWeeklyAiInsight(endDateStr: String): Result<WeeklySummaryDto>
}