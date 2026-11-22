package com.example.safekid.ui.favorites

import com.example.safekid.data.model.ActivityItem

data class FavoritesUiState(
    val favoriteItems: List<ActivityItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
