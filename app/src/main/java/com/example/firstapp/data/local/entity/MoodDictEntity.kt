package com.example.firstapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "moods_dict")
data class MoodDictEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String,           

    val name: String,         
    val iconName: String,
    
    val isActive: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)