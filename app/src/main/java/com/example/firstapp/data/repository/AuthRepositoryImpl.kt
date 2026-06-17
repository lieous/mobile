package com.example.firstapp.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.firstapp.data.local.dao.DayMetricsDao
import com.example.firstapp.data.local.dao.GoalDao
import com.example.firstapp.data.local.dao.HabitDao
import com.example.firstapp.data.local.dao.SymptomDao
import com.example.firstapp.data.remote.api.BackendApi
import com.example.firstapp.data.remote.dto.AuthRequest
import com.example.firstapp.data.remote.dto.AuthResponse
import com.example.firstapp.data.remote.dto.GoogleAuthRequest
import com.example.firstapp.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val context: Context,
    private val api: BackendApi,
    private val metricsDao: DayMetricsDao,
    private val goalDao: GoalDao,
    private val habitDao: HabitDao,
    private val symptomDao: SymptomDao
) : AuthRepository {

    private object Keys {
        val JWT_TOKEN = stringPreferencesKey("jwt_token")
        val LAST_SYNC = longPreferencesKey("last_sync_timestamp")
        val USER_ID = stringPreferencesKey("user_id")
    }

    private suspend fun clearUserData() {
        try {
            metricsDao.clearMetrics()
            goalDao.clearGoals()
            habitDao.clearHabitLogs()
            habitDao.clearHabits()
            symptomDao.clearSymptomLogs()
            Log.d("AuthRepository", "Таблицы БД успешно очищены")
        } catch (e: Exception) {
            Log.e("AuthRepository", "Ошибка при очистке БД: ${e.message}")
        }
    }

    override suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.login(AuthRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                withContext(Dispatchers.IO) {
                    
                    context.userPrefsDataStore.edit { it.clear() }
                    clearUserData()
                }
                saveToken(authResponse.token)
                saveUserId(authResponse.userId)
                saveLastSyncTimestamp(0L)
                Result.success(authResponse)
            } else { Result.failure(Exception("Неверный email или пароль")) }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun register(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.register(AuthRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                withContext(Dispatchers.IO) {
                    context.userPrefsDataStore.edit { it.clear() }
                    clearUserData()
                }
                saveToken(authResponse.token)
                saveUserId(authResponse.userId)
                saveLastSyncTimestamp(0L)
                Result.success(authResponse)
            } else { Result.failure(Exception("Ошибка регистрации")) }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun logout() {
        withContext(Dispatchers.IO) {
            try {
                
                context.authPrefsDataStore.edit { it.clear() }

                
                context.userPrefsDataStore.edit { it.clear() }

                
                clearUserData()

                Log.d("AuthRepository", "Устройство полностью очищено от данных пользователя")
            } catch (e: Exception) {
                Log.e("AuthRepository", "Ошибка при логауте: ${e.message}")
            }
        }
    }

    override suspend fun getToken() = context.authPrefsDataStore.data.map { it[Keys.JWT_TOKEN] }.first()
    override suspend fun saveToken(token: String) { context.authPrefsDataStore.edit { it[Keys.JWT_TOKEN] = token } }

    override suspend fun getUserId() = context.authPrefsDataStore.data.map { it[Keys.USER_ID] }.first()
    override suspend fun saveUserId(userId: String) { context.authPrefsDataStore.edit { it[Keys.USER_ID] = userId } }

    override suspend fun getLastSyncTimestamp() = context.authPrefsDataStore.data.map { it[Keys.LAST_SYNC] ?: 0L }.first()
    override suspend fun saveLastSyncTimestamp(timestamp: Long) { context.authPrefsDataStore.edit { it[Keys.LAST_SYNC] = timestamp } }
    override suspend fun loginWithGoogle(idToken: String): Result<AuthResponse> {
        return try {
            val response = api.googleAuth(GoogleAuthRequest(idToken))
            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                withContext(Dispatchers.IO) {
                    context.userPrefsDataStore.edit { it.clear() }
                    clearUserData()
                }
                saveToken(authResponse.token)
                saveUserId(authResponse.userId)
                saveLastSyncTimestamp(0L)
                Result.success(authResponse)
            } else { Result.failure(Exception("Ошибка авторизации Google на сервере")) }
        } catch (e: Exception) { Result.failure(e) }
    }
}