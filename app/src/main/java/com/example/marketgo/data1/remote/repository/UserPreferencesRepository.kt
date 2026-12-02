package com.example.marketgo.data1.remote.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val HAS_SEEN_WELCOME = booleanPreferencesKey("has_seen_welcome")
    }

    private val preferences: Flow<Preferences> = dataStore.data
        .catch {
            if (it is IOException) emit(emptyPreferences()) else throw it
        }

    val isDarkTheme: Flow<Boolean> = preferences.map { it[IS_DARK_THEME] ?: false }
    val notificationsEnabled: Flow<Boolean> = preferences.map { it[NOTIFICATIONS_ENABLED] ?: true }
    val hasSeenWelcome: Flow<Boolean> = preferences.map { it[HAS_SEEN_WELCOME] ?: false }

    suspend fun saveDarkTheme(isDarkTheme: Boolean) {
        dataStore.edit { it[IS_DARK_THEME] = isDarkTheme }
    }

    suspend fun saveNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun saveHasSeenWelcome() {
        dataStore.edit { it[HAS_SEEN_WELCOME] = true }
    }
}