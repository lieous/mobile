package com.example.firstapp.data.remote

import android.util.Log
import com.example.firstapp.data.local.dao.*
import com.example.firstapp.data.local.entity.*
import com.example.firstapp.data.remote.api.BackendApi
import com.example.firstapp.data.remote.dto.SyncDataDto
import com.example.firstapp.domain.model.UserProfile
import com.example.firstapp.domain.repository.AuthRepository
import com.example.firstapp.domain.repository.ProfileRepository
import com.example.firstapp.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

class SyncManager(
    private val api: BackendApi,
    private val authRepo: AuthRepository,
    private val profileRepo: ProfileRepository,
    private val settingsRepo: SettingsRepository,
    private val metricsDao: DayMetricsDao,
    private val goalDao: GoalDao,
    private val habitDao: HabitDao,
    private val symptomDao: SymptomDao,
    private val moodDao: MoodDao
) {

    suspend fun performSync(): Boolean = withContext(Dispatchers.IO) {
        val token = authRepo.getToken()
        if (token.isNullOrEmpty()) return@withContext true

        return@withContext try {
            pushData()
            pullData()
            true
        } catch (e: Exception) {
            Log.e("SyncManager", "Ошибка синхронизации: ${e.message}")
            false
        }
    }

    suspend fun performInitialSync(): Boolean = withContext(Dispatchers.IO) {
        val token = authRepo.getToken()
        if (token.isNullOrEmpty()) return@withContext true
        return@withContext try {
            pullData()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun pushDataBeforeLogout() = withContext(Dispatchers.IO) {
        try { pushData() } catch (e: Exception) {  }
    }

    private suspend fun pushData() {
        val userId = authRepo.getUserId() ?: ""
        val profile = profileRepo.userProfile.first()
        val settings = settingsRepo.userSettings.first()

        val unsyncedMetrics = metricsDao.getUnsyncedMetrics()
        val unsyncedGoals = goalDao.getUnsyncedGoals()
        val unsyncedHabits = habitDao.getUnsyncedHabits()
        val unsyncedHabitLogs = habitDao.getUnsyncedHabitLogs()
        val unsyncedSymptomLogs = symptomDao.getUnsyncedSymptomLogs()

        
        val syncData = SyncDataDto(
            lastSyncTimestamp = authRepo.getLastSyncTimestamp(),
            profile = mapOf(
                "name" to profile.name,
                "age" to profile.age,
                "gender" to profile.gender,
                "weight" to profile.weight,
                "height" to profile.height
            ),
            settings = mapOf(
                "targetSteps" to settings.targetSteps,
                "targetWater" to settings.targetWaterLiters,
                "showGlucose" to settings.showGlucose,
                "showBp" to settings.showBloodPressure,
                "showNutrition" to settings.showNutrition
            ),
            metrics = unsyncedMetrics.map { it.toDto(userId) },
            goals = unsyncedGoals.map { it.toDto() },
            habitsDict = unsyncedHabits.map { it.toDto() },
            habitLogs = unsyncedHabitLogs.map { it.toDto() },
            symptomLogs = unsyncedSymptomLogs.map { it.toDto() }
        )

        val response = api.pushData(syncData)
        if (response.isSuccessful) {
            if (unsyncedMetrics.isNotEmpty()) metricsDao.markAsSynced(unsyncedMetrics.map { it.date })
            if (unsyncedGoals.isNotEmpty()) goalDao.markAsSynced(unsyncedGoals.map { it.id })
            if (unsyncedHabits.isNotEmpty()) habitDao.markHabitsAsSynced(unsyncedHabits.map { it.id })
            if (unsyncedHabitLogs.isNotEmpty()) habitDao.markLogsAsSynced()
            if (unsyncedSymptomLogs.isNotEmpty()) symptomDao.markLogsAsSynced(unsyncedSymptomLogs.map { it.logId })
        }
    }

    private suspend fun pullData() {
        val lastSync = authRepo.getLastSyncTimestamp()
        val response = api.pullData(lastSync)

        if (response.isSuccessful) {
            val data = response.body() ?: return

            
            data.symptomDict?.let { dicts ->
                symptomDao.insertSymptomDictList(dicts.map { it.toEntity() })
            }
            data.moodDict?.let { dicts ->
                moodDao.insertMoodDictList(dicts.map { it.toEntity() })
            }

            
            data.metrics?.forEach { metricsDao.saveDayMetrics(it.toEntity()) }
            data.goals?.forEach { goalDao.saveGoal(it.toEntity()) }
            data.habitsDict?.forEach { habitDao.saveHabit(it.toEntity()) }
            data.habitLogs?.forEach { habitDao.saveHabitLog(it.toEntity()) }
            data.symptomLogs?.let { logs ->
                symptomDao.saveSymptomLogsFromServer(logs.map { it.toEntity() })
            }

            
            data.profile?.let { profileMap ->
                val name = profileMap["name"]?.toString() ?: ""
                val age = profileMap["age"]?.toString() ?: ""
                val gender = profileMap["gender"]?.toString() ?: ""
                val weight = profileMap["weight"]?.toString() ?: ""
                val height = profileMap["height"]?.toString() ?: ""
                profileRepo.saveProfile(UserProfile(name, age, gender, weight, height, null))
            }

            authRepo.saveLastSyncTimestamp(data.lastSyncTimestamp)
        }
    }

    
    private fun DayMetricsEntity.toDto(userId: String) = SyncDataDto.DayMetricDto(
        id = UUID.nameUUIDFromBytes((userId + this.date).toByteArray()).toString(),
        date = this.date, steps = this.steps, waterLiters = this.waterLiters,
        energyKcalConsumed = this.energyKcalConsumed, energyKcalBurned = this.energyKcalBurned,
        sleepMinutes = this.sleepMinutes, proteinGrams = this.proteinGrams,
        carbGrams = this.carbGrams, fatGrams = this.fatGrams,
        glucose = this.glucose, systolicBp = this.systolicBP, diastolicBp = this.diastolicBP,
        sleepQuality = this.sleepQuality, moodEmotion = this.moodEmotion,
        diaryText = this.diaryText, updatedAt = this.updatedAt
    )

    private fun SyncDataDto.DayMetricDto.toEntity() = DayMetricsEntity(
        date = this.date, steps = this.steps, waterLiters = this.waterLiters,
        energyKcalConsumed = this.energyKcalConsumed, energyKcalBurned = this.energyKcalBurned,
        sleepMinutes = this.sleepMinutes, proteinGrams = this.proteinGrams,
        carbGrams = this.carbGrams, fatGrams = this.fatGrams,
        glucose = this.glucose, systolicBP = this.systolicBp, diastolicBP = this.diastolicBp,
        sleepQuality = this.sleepQuality, moodEmotion = this.moodEmotion,
        diaryText = this.diaryText, isSynced = true, updatedAt = this.updatedAt
    )

    
    private fun GoalEntity.toDto() = SyncDataDto.GoalDto(
        id = this.id, title = this.title, date = this.date, time = this.time,
        isCompleted = this.isCompleted, updatedAt = this.updatedAt,
        deletedAt = if (this.isDeleted) this.updatedAt else null
    )
    private fun SyncDataDto.GoalDto.toEntity() = GoalEntity(
        id = this.id, title = this.title, date = this.date, time = this.time,
        isCompleted = this.isCompleted, isDeleted = (this.deletedAt != null),
        isSynced = true, updatedAt = this.updatedAt
    )

    
    private fun HabitEntity.toDto() = SyncDataDto.HabitDictDto(
        id = this.id, name = this.name, iconName = this.iconName,
        colorHex = this.colorHex, isActive = this.isActive, updatedAt = this.updatedAt
    )
    private fun SyncDataDto.HabitDictDto.toEntity() = HabitEntity(
        id = this.id, name = this.name, iconName = this.iconName,
        colorHex = this.colorHex, isActive = this.isActive,
        isSynced = true, updatedAt = this.updatedAt
    )
    private fun HabitLogEntity.toDto() = SyncDataDto.HabitLogDto(
        habitId = this.habitId, date = this.date,
        isCompleted = this.isCompleted, updatedAt = this.updatedAt
    )
    private fun SyncDataDto.HabitLogDto.toEntity() = HabitLogEntity(
        habitId = this.habitId, date = this.date,
        isCompleted = this.isCompleted, isSynced = true, updatedAt = this.updatedAt
    )

    
    private fun SyncDataDto.SymptomDictDto.toEntity() = SymptomDictEntity(
        id = this.id, name = this.name, iconName = this.iconName, isActive = this.isActive, updatedAt = this.updatedAt
    )

    private fun SyncDataDto.MoodDictDto.toEntity() = MoodDictEntity(
        id = this.id, name = this.name, iconName = this.iconName, isActive = this.isActive, updatedAt = this.updatedAt
    )

    private fun SymptomLogEntity.toDto() = SyncDataDto.SymptomLogDto(
        id = this.logId, symptomId = this.symptomId, date = this.date, isActive = this.isActive, updatedAt = this.updatedAt
    )

    private fun SyncDataDto.SymptomLogDto.toEntity() = SymptomLogEntity(
        logId = this.id, symptomId = this.symptomId, date = this.date, isActive = this.isActive, isSynced = true, updatedAt = this.updatedAt
    )
}