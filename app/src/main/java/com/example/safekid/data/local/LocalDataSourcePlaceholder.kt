package com.example.safekid.data.local

/**
 * Placeholder interface for future Room / Local Database integration.
 */
interface LocalDataSourcePlaceholder {
    suspend fun saveCachedData(data: String)
    suspend fun getCachedData(): String?
}
