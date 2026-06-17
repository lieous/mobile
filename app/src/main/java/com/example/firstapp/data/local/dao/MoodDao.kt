package com.example.firstapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.firstapp.data.local.entity.MoodDictEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {

    
    @Query("SELECT * FROM moods_dict WHERE isActive = 1")
    fun getActiveMoods(): Flow<List<MoodDictEntity>>

    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodDictList(moods: List<MoodDictEntity>)

    
    @Query("DELETE FROM moods_dict")
    suspend fun clearMoodsDict()
}