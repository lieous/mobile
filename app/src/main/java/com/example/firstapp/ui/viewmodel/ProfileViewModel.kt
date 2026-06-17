package com.example.firstapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstapp.data.remote.SyncManager
import com.example.firstapp.domain.model.UserProfile
import com.example.firstapp.domain.model.UserSettings
import com.example.firstapp.domain.repository.AuthRepository
import com.example.firstapp.domain.repository.ProfileRepository
import com.example.firstapp.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val syncManager: SyncManager
) : ViewModel() {

    val settings = settingsRepository.userSettings.stateIn(
        viewModelScope, SharingStarted.Lazily, UserSettings(true, false, true)
    )

    val profile = profileRepository.userProfile.stateIn(
        viewModelScope, SharingStarted.Lazily, UserProfile("User", "20", "Female", "50", "160", null)
    )

    
    fun toggleBloodPressure(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setBloodPressureEnabled(enabled)
        syncManager.performSync()
    }

    fun toggleGlucose(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setGlucoseEnabled(enabled)
        syncManager.performSync()
    }

    fun toggleNutrition(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setNutritionEnabled(enabled)
        syncManager.performSync()
    }

    fun saveProfile(name: String, age: String, gender: String, weight: String, height: String) {
        viewModelScope.launch {
            val newProfile = UserProfile(name, age, gender, weight, height, profile.value.avatarUri)
            profileRepository.saveProfile(newProfile)

            
            syncManager.performSync()
        }
    }

    fun saveAvatar(uri: String) = viewModelScope.launch {
        profileRepository.saveAvatar(uri)
        
    }

    
    fun logout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                Log.d("ProfileViewModel", "Шаг 1: Отправляем локальные данные на сервер...")
                syncManager.performSync()
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Ошибка синхронизации перед выходом: ${e.message}")
            } finally {
                Log.d("ProfileViewModel", "Шаг 2: Стираем данные с устройства...")
                authRepository.logout()

                Log.d("ProfileViewModel", "Шаг 3: Переход на экран авторизации.")
                onLogoutComplete()
            }
        }
    }

    fun setHealthConnectLinked(isLinked: Boolean) = viewModelScope.launch {
        settingsRepository.setHealthConnectLinked(isLinked)
    }
}