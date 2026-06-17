package com.example.firstapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val date: String,
    val time: String? = null,
    val isCompleted: Boolean = false,

    
    val isDeleted: Boolean = false, 
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)