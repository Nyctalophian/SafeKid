package com.example.safekid.data.preferences

/**
 * Placeholder interface for future DataStore / SharedPreferences integration.
 */
interface UserPreferencesPlaceholder {
    suspend fun setMonitoringModeActive(active: Boolean)
    suspend fun isMonitoringModeActive(): Boolean
}
