package com.example.safekid.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.safekid.data.model.NotificationType
import com.example.safekid.data.repository.SafeKidRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: SafeKidRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            repository.getActivities().collectLatest { activities ->
                _uiState.value = _uiState.value.copy(
                    recentActivities = activities
                )
            }
        }
        viewModelScope.launch {
            repository.getChildDevices().collectLatest { devices ->
                _uiState.value = _uiState.value.copy(childDevices = devices)
            }
        }
        viewModelScope.launch {
            repository.getNotifications().collectLatest { notifications ->
                _uiState.value = _uiState.value.copy(
                    alertCount = notifications.count { it.type == NotificationType.PERINGATAN && !it.isRead }
                )
            }
        }
    }

    fun toggleFavorite(activityId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(activityId)
        }
    }

    companion object {
        fun factory(
            repository: SafeKidRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                    return HomeViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
