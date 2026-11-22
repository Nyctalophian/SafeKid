package com.example.safekid.ui.home

import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ChildDevice

data class HomeUiState(
    val childDevices: List<ChildDevice> = emptyList(),
    val recentActivities: List<ActivityItem> = emptyList(),
    val alertCount: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
