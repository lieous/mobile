package com.example.firstapp.data.health

import android.content.Context
import android.content.Intent
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

// Модель для возврата данных
data class HealthDataDto(
    val steps: Long = 0L,
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val fat: Double = 0.0,
    val carbs: Double = 0.0,
    val sleepMinutes: Long = 0L
)

class HealthConnectManager(private val context: Context) {

    // Проверяем, доступен ли Health Connect на устройстве
    fun isAvailable(): Boolean = HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    // Получаем клиент
    private val healthConnectClient by lazy { HealthConnectClient.getOrCreate(context) }

    // Разделяем разрешения, чтобы проверять их по отдельности
    private val permSteps = HealthPermission.getReadPermission(StepsRecord::class)
    private val permNutrition = HealthPermission.getReadPermission(NutritionRecord::class)
    private val permSleep = HealthPermission.getReadPermission(SleepSessionRecord::class)

    // Список всех нужных нам прав
    val permissions = setOf(permSteps, permNutrition, permSleep)

    // 1. Проверка: даны ли абсолютно ВСЕ права
    suspend fun hasAllPermissions(): Boolean {
        if (!isAvailable()) return false
        return try {
            val granted = healthConnectClient.permissionController.getGrantedPermissions()
            granted.containsAll(permissions)
        } catch (e: Exception) {
            false
        }
    }

    // 2. Проверка: дано ли хотя бы ОДНО любое разрешение
    suspend fun hasAnyPermission(): Boolean {
        if (!isAvailable()) return false
        return try {
            val granted = healthConnectClient.permissionController.getGrantedPermissions()
            granted.intersect(permissions).isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }

    // 3. Интент для открытия системных настроек Health Connect (для управления разрешениями)
    fun getHealthConnectSettingsIntent(): Intent {
        return Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
    }

    // Главная функция получения данных
    suspend fun getTodayHealthData(): HealthDataDto {
        if (!isAvailable()) return HealthDataDto()

        // Получаем список того, что РЕАЛЬНО разрешил пользователь прямо сейчас
        val granted = healthConnectClient.permissionController.getGrantedPermissions()

        val startOfDay = ZonedDateTime.now(ZoneId.systemDefault()).toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant()
        val now = Instant.now()

        // Таймфреймы
        val timeRangeDay = TimeRangeFilter.between(startOfDay, now)
        val sleepTimeRange = TimeRangeFilter.between(now.minus(24, ChronoUnit.HOURS), now)

        var steps = 0L
        var calories = 0.0
        var protein = 0.0
        var fat = 0.0
        var carbs = 0.0
        var sleepMinutes = 0L

        try {
            // Читаем ШАГИ, только если есть разрешение
            if (granted.contains(permSteps)) {
                val response = healthConnectClient.aggregate(
                    AggregateRequest(setOf(StepsRecord.COUNT_TOTAL), timeRangeDay)
                )
                steps = response[StepsRecord.COUNT_TOTAL] ?: 0L
            }

            // Читаем ПИТАНИЕ, только если есть разрешение
            if (granted.contains(permNutrition)) {
                val response = healthConnectClient.aggregate(
                    AggregateRequest(
                        metrics = setOf(
                            NutritionRecord.ENERGY_TOTAL,
                            NutritionRecord.PROTEIN_TOTAL,
                            NutritionRecord.TOTAL_FAT_TOTAL,
                            NutritionRecord.TOTAL_CARBOHYDRATE_TOTAL
                        ),
                        timeRangeFilter = timeRangeDay
                    )
                )
                calories = response[NutritionRecord.ENERGY_TOTAL]?.inKilocalories ?: 0.0
                protein = response[NutritionRecord.PROTEIN_TOTAL]?.inGrams ?: 0.0
                fat = response[NutritionRecord.TOTAL_FAT_TOTAL]?.inGrams ?: 0.0
                carbs = response[NutritionRecord.TOTAL_CARBOHYDRATE_TOTAL]?.inGrams ?: 0.0
            }

            // Читаем СОН, только если есть разрешение
            if (granted.contains(permSleep)) {
                val response = healthConnectClient.aggregate(
                    AggregateRequest(setOf(SleepSessionRecord.SLEEP_DURATION_TOTAL), sleepTimeRange)
                )
                sleepMinutes = response[SleepSessionRecord.SLEEP_DURATION_TOTAL]?.toMinutes() ?: 0L
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return HealthDataDto(steps, calories, protein, fat, carbs, sleepMinutes)
    }
}