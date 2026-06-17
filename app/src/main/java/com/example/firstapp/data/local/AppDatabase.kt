package com.example.firstapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.firstapp.data.local.dao.*
import com.example.firstapp.data.local.entity.*

@Database(
    entities = [
        DayMetricsEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        SymptomDictEntity::class,
        SymptomLogEntity::class,
        GoalEntity::class,
        MoodDictEntity::class 
    ],
    version = 11, 
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dayMetricsDao(): DayMetricsDao
    abstract fun habitDao(): HabitDao
    abstract fun symptomDao(): SymptomDao
    abstract fun goalDao(): GoalDao
    abstract fun moodDao(): MoodDao 
}