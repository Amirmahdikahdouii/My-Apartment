package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "building_manager_prefs",
)

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

class AppPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BUILDING_NAME = stringPreferencesKey("building_name")
        val HAS_CUSTOM_UNIT_ORDER = booleanPreferencesKey("has_custom_unit_order")
    }

    val themePreference: Flow<ThemePreference> = context.appPreferencesDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE]
        ThemePreference.entries.firstOrNull { it.name == raw } ?: ThemePreference.SYSTEM
    }

    val buildingName: Flow<String> = context.appPreferencesDataStore.data.map { prefs ->
        prefs[Keys.BUILDING_NAME] ?: "ساختمان من"
    }

    val hasCustomUnitOrder: Flow<Boolean> = context.appPreferencesDataStore.data.map { prefs ->
        prefs[Keys.HAS_CUSTOM_UNIT_ORDER] ?: false
    }

    suspend fun setThemePreference(mode: ThemePreference) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setBuildingName(name: String) {
        val cleaned = name.trim().ifBlank { "ساختمان من" }
        context.appPreferencesDataStore.edit { prefs ->
            prefs[Keys.BUILDING_NAME] = cleaned
        }
    }

    suspend fun setHasCustomUnitOrder(custom: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[Keys.HAS_CUSTOM_UNIT_ORDER] = custom
        }
    }
}
