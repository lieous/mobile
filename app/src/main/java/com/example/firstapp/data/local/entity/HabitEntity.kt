package com.example.firstapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits_dict")
data class HabitEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val iconName: String,
    val colorHex: String,
    val isActive: Boolean = true,
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)