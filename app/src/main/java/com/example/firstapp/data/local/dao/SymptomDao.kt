package com.example.firstapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.firstapp.data.local.entity.SymptomDictEntity
import com.example.firstapp.data.local.entity.SymptomLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SymptomDao {

    @Query("SELECT * FROM symptoms_dict WHERE isActive = 1")
    fun getActiveSymptomsDict(): Flow<List<SymptomDictEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptomDictList(dicts: List<SymptomDictEntity>)

    
    @Query("SELECT * FROM symptom_logs WHERE date = :date AND isActive = 1")
    fun getActiveSymptomLogsForDate(date: String): Flow<List<SymptomLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptomLog(log: SymptomLogEntity)

    @Query("""
        UPDATE symptom_logs 
        SET isActive = 0, isSynced = 0, updatedAt = :timestamp 
        WHERE date = :date AND symptomId = :symptomId
    """)
    suspend fun softDeleteSymptomLog(date: String, symptomId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Query("SELECT * FROM symptom_logs WHERE isSynced = 0")
    suspend fun getUnsyncedSymptomLogs(): List<SymptomLogEntity>

    
    @Query("UPDATE symptom_logs SET isSynced = 1 WHERE logId IN (:ids)")
    suspend fun markLogsAsSynced(ids: List<String>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSymptomLogsFromServer(logs: List<SymptomLogEntity>)

    @Query("DELETE FROM symptom_logs")
    suspend fun clearSymptomLogs()
    
    @Query("SELECT * FROM symptom_logs WHERE date BETWEEN :startDate AND :endDate AND isActive = 1")
    fun getSymptomLogsForPeriod(startDate: String, endDate: String): Flow<List<SymptomLogEntity>>
    
}