package com.example.firstapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.firstapp.data.local.entity.DayMetricsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DayMetricsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDayMetrics(metrics: DayMetricsEntity)

    @Query("SELECT * FROM day_metrics WHERE date = :date")
    fun getMetricsForDate(date: String): Flow<DayMetricsEntity?>

    @Query("SELECT * FROM day_metrics WHERE date LIKE :monthPrefix")
    fun getMetricsForMonth(monthPrefix: String): Flow<List<DayMetricsEntity>>

    @Query("UPDATE day_metrics SET steps = :steps WHERE date = :date")
    suspend fun updateSteps(date: String, steps: Int)

    
    @Query("SELECT * FROM day_metrics WHERE isSynced = 0")
    suspend fun getUnsyncedMetrics(): List<DayMetricsEntity>

    @Query("UPDATE day_metrics SET isSynced = 1 WHERE date IN (:dates)")
    suspend fun markAsSynced(dates: List<String>)

    
    @Query("DELETE FROM day_metrics")
    suspend fun clearMetrics()

    
    @Query("SELECT * FROM day_metrics WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getMetricsForPeriod(startDate: String, endDate: String): Flow<List<DayMetricsEntity>>
}