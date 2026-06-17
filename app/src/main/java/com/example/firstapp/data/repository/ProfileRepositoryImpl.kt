package com.example.firstapp.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.firstapp.domain.model.UserProfile
import com.example.firstapp.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepositoryImpl(private val context: Context) : ProfileRepository {

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val AGE = stringPreferencesKey("age")
        val GENDER = stringPreferencesKey("gender")
        val WEIGHT = stringPreferencesKey("weight")
        val HEIGHT = stringPreferencesKey("height")
        val AVATAR = stringPreferencesKey("avatar")
    }

    
    override val userProfile: Flow<UserProfile> = context.userPrefsDataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "",
            age = prefs[Keys.AGE] ?: "",
            gender = prefs[Keys.GENDER] ?: "",
            weight = prefs[Keys.WEIGHT] ?: "",
            height = prefs[Keys.HEIGHT] ?: "",
            avatarUri = prefs[Keys.AVATAR]
        )
    }

    override suspend fun saveProfile(profile: UserProfile) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name
            prefs[Keys.AGE] = profile.age
            prefs[Keys.GENDER] = profile.gender
            prefs[Keys.WEIGHT] = profile.weight
            prefs[Keys.HEIGHT] = profile.height
        }
    }

    override suspend fun saveAvatar(uri: String) {
        context.userPrefsDataStore.edit { it[Keys.AVATAR] = uri }
    }
}