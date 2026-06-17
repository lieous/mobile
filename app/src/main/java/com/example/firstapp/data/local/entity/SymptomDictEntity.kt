package com.example.firstapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "symptoms_dict")
data class SymptomDictEntity(
    @PrimaryKey(autoGenerate = false) 
    val id: Long,

    val name: String,         
    val iconName: String,     

    val isActive: Boolean = true, 
    val updatedAt: Long = System.currentTimeMillis()
)