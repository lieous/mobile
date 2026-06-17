package com.example.firstapp.data.mapper

import com.example.firstapp.data.local.entity.DayMetricsEntity
import com.example.firstapp.data.local.entity.GoalEntity
import com.example.firstapp.data.local.entity.MoodDictEntity
import com.example.firstapp.data.local.entity.SymptomDictEntity
import com.example.firstapp.data.local.model.DailyHabitDto
import com.example.firstapp.domain.model.DailyHabit
import com.example.firstapp.domain.model.DayMetrics
import com.example.firstapp.domain.model.Goal
import com.example.firstapp.domain.model.Mood
import com.example.firstapp.domain.model.Symptom


fun DayMetricsEntity.toDomain() = DayMetrics(
    date = date, steps = steps, waterLiters = waterLiters,
    energyKcalConsumed = energyKcalConsumed, energyKcalBurned = energyKcalBurned,
    sleepMinutes = sleepMinutes,
    proteinGrams = proteinGrams, carbGrams = carbGrams, fatGrams = fatGrams,
    sleepQuality = sleepQuality, glucose = glucose,
    systolicBP = systolicBP, diastolicBP = diastolicBP,
    moodEmotion = moodEmotion, diaryText = diaryText
)

fun DayMetrics.toEntity() = DayMetricsEntity(
    date = date, steps = steps, waterLiters = waterLiters,
    energyKcalConsumed = energyKcalConsumed, energyKcalBurned = energyKcalBurned,
    sleepMinutes = sleepMinutes,
    proteinGrams = proteinGrams, carbGrams = carbGrams, fatGrams = fatGrams,
    glucose = glucose,
    systolicBP = systolicBP, diastolicBP = diastolicBP,
    moodEmotion = moodEmotion, diaryText = diaryText,
    sleepQuality = sleepQuality,
    isSynced = false,
    updatedAt = System.currentTimeMillis()
)


fun GoalEntity.toDomain() = Goal(
    id = id,
    title = title,
    date = date,
    time = time,
    isCompleted = isCompleted
)

fun Goal.toEntity() = GoalEntity(
    id = id,
    title = title,
    date = date,
    time = time,
    isCompleted = isCompleted
)


fun DailyHabitDto.toDomain() = DailyHabit(
    id = id, name = name, isCompleted = isCompleted
)

fun SymptomDictEntity.toDomain() = Symptom(
    id = id, name = name, iconName = iconName
)

fun MoodDictEntity.toDomain() = Mood(
    id = id,
    label = name,
    iconName = iconName
)