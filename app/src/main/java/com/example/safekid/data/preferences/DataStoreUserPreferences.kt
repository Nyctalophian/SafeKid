package com.example.safekid.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.safeKidDataStore by preferencesDataStore(name = "safekid_prefs")

/** Implementasi [UserPreferencesPlaceholder] berbasis Jetpack DataStore. */
class DataStoreUserPreferences(
    context: Context
) : UserPreferencesPlaceholder {

    private val dataStore = context.applicationContext.safeKidDataStore

    override suspend fun setMonitoringModeActive(active: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_MONITORING_ACTIVE] = active }
    }

    override suspend fun isMonitoringModeActive(): Boolean =
        dataStore.data.map { prefs -> prefs[KEY_MONITORING_ACTIVE] ?: false }.first()

    private companion object {
        val KEY_MONITORING_ACTIVE = booleanPreferencesKey("monitoring_mode_active")
    }
}
