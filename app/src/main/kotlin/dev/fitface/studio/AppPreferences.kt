package dev.fitface.studio

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fitFaceDataStore by preferencesDataStore(name = "fitface_app_preferences")

private val THEME_MODE = stringPreferencesKey("theme_mode")

/** Small app-level preferences. Existing Room databases and feature preferences stay untouched. */
val Context.fitFacePreferences
    get() = fitFaceDataStore

val Context.themeMode: Flow<String>
    get() = fitFaceDataStore.data.map { preferences ->
        preferences[THEME_MODE] ?: THEME_SYSTEM
    }

suspend fun Context.setThemeMode(mode: String) {
    fitFaceDataStore.edit { preferences -> preferences[THEME_MODE] = mode }
}

const val THEME_SYSTEM = "system"
const val THEME_LIGHT = "light"
const val THEME_DARK = "dark"
