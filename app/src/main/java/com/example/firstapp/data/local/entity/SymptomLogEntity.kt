package com.example.firstapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "symptom_logs",
    foreignKeys = [
        ForeignKey(
            entity = SymptomDictEntity::class,
            parentColumns = ["id"],
            childColumns = ["symptomId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("date"), Index("symptomId")]
)
data class SymptomLogEntity(
    @PrimaryKey
    val logId: String = UUID.randomUUID().toString(), 

    val symptomId: Long, 
    val date: String,
    
    val isActive: Boolean = true, 
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)