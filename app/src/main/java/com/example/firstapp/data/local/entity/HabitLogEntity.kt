package com.example.firstapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "habit_logs",
    primaryKeys =["habitId", "date"],
    foreignKeys =[
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices =[Index("date")]
)
data class HabitLogEntity(
    val habitId: String,
    val date: String,
    val isCompleted: Boolean = false,
    
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)