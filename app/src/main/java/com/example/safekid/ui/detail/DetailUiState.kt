package com.example.safekid.ui.detail

import com.example.safekid.data.model.ActivityItem

data class DetailUiState(
    val activityItem: ActivityItem? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
