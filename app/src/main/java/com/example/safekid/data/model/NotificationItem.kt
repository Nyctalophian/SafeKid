package com.example.safekid.data.model

enum class NotificationType {
    PERINGATAN,
    INFORMASI
}

enum class NotificationSeverity {
    DICEGAH,
    PERLU_DITINJAU,
    SELESAI
}

data class NotificationItem(
    val id: String,
    val title: String,
    val domainName: String? = null,
    val timestamp: String,
    val message: String,
    val type: NotificationType,
    val severity: NotificationSeverity,
    val statusLabel: String,
    val actionLabel: String? = null,
    val isRead: Boolean = false,
    val relatedActivityId: String? = null
)