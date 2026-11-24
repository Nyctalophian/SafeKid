package com.example.safekid.ui.notification

import com.example.safekid.data.model.ChildDevice
import com.example.safekid.data.model.NotificationItem

enum class NotificationFilterTab {
    SEMUA,
    PERINGATAN,
    INFORMASI
}

data class NotificationUiState(
    val activeDevice: ChildDevice? = null,
    val notifications: List<NotificationItem> = emptyList(),
    val selectedTab: NotificationFilterTab = NotificationFilterTab.SEMUA,
    val totalCount: Int = 0,
    val warningCount: Int = 0,
    val infoCount: Int = 0,
    val unreadCount: Int = 0,
    val isLoading: Boolean = false
)