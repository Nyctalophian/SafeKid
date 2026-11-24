package com.example.safekid.ui.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.safekid.data.model.NotificationItem
import com.example.safekid.data.model.NotificationType
import com.example.safekid.data.repository.SafeKidRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val repository: SafeKidRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    private var allNotifications: List<NotificationItem> = emptyList()

    init {
        observeNotifications()
        observeDevices()
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            repository.getNotifications().collectLatest { list ->
                allNotifications = list
                updateState(list, _uiState.value.selectedTab)
            }
        }
    }

    private fun observeDevices() {
        viewModelScope.launch {
            repository.getChildDevices().collectLatest { devices ->
                _uiState.value = _uiState.value.copy(
                    activeDevice = devices.firstOrNull()
                )
            }
        }
    }

    fun selectTab(tab: NotificationFilterTab) {
        updateState(allNotifications, tab)
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(notificationId)
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    fun simulateRiskyActivity(isBlocked: Boolean) {
        viewModelScope.launch {
            repository.simulateRiskyActivity(isBlocked)
        }
    }

    private fun updateState(
        list: List<NotificationItem>,
        tab: NotificationFilterTab
    ) {
        val filtered = when (tab) {
            NotificationFilterTab.SEMUA -> list
            NotificationFilterTab.PERINGATAN -> list.filter { it.type == NotificationType.PERINGATAN }
            NotificationFilterTab.INFORMASI -> list.filter { it.type == NotificationType.INFORMASI }
        }

        _uiState.value = _uiState.value.copy(
            notifications = filtered,
            selectedTab = tab,
            totalCount = list.size,
            warningCount = list.count { it.type == NotificationType.PERINGATAN },
            infoCount = list.count { it.type == NotificationType.INFORMASI },
            unreadCount = list.count { !it.isRead }
        )
    }

    companion object {
        fun factory(
            repository: SafeKidRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(NotificationViewModel::class.java)) {
                    return NotificationViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}