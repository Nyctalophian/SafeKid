package com.example.safekid.ui.screen

import com.example.safekid.data.model.ActivityItem

data class ActivityUiState(
    val activities: List<ActivityItem> = emptyList(),
    val searchQuery: String = "",
    val selectedFilterIndex: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
