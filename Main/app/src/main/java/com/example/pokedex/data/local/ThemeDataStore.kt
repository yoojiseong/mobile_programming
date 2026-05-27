package com.example.pokedex.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_prefs")
private val THEME_KEY = booleanPreferencesKey("is_dark")

class ThemeDataStore(private val context: Context) {
    val isDark: Flow<Boolean> = context.themeDataStore.data
        .map { preferences ->
            preferences[THEME_KEY] ?: true // Default to dark theme
        }

    suspend fun setDark(isDark: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[THEME_KEY] = isDark
        }
    }
}
