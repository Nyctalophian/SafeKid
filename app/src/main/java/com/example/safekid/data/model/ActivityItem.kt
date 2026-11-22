package com.example.safekid.data.model

enum class ActivityStatus {
    DIZINKAN,
    PERLU_DITINJAU,
    DIBLOKIR
}

data class ActivityItem(
    val id: String,
    val domainName: String,
    val timestamp: String,
    val duration: String,
    val category: String,
    val status: ActivityStatus,
    val isFavorite: Boolean = false,
    val details: String = ""
)
