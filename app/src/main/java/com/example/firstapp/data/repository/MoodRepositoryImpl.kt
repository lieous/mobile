package com.example.firstapp.data.repository

import com.example.firstapp.data.local.dao.MoodDao
import com.example.firstapp.data.mapper.toDomain
import com.example.firstapp.domain.model.Mood
import com.example.firstapp.domain.repository.MoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MoodRepositoryImpl(
    private val dao: MoodDao
) : MoodRepository {

    override fun getActiveMoods(): Flow<List<Mood>> {
        return dao.getActiveMoods().map { list ->
            list.map { it.toDomain() }
        }
    }
}