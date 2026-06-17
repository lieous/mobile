package com.example.firstapp.domain.model

data class Goal(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val date: String,    
    val time: String? = null, 
    val isCompleted: Boolean = false
)