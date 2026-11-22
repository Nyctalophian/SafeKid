package com.example.safekid.ui.home

import androidx.compose.runtime.Composable

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToActivity: () -> Unit,
    onNavigateToFavorites: () -> Unit
) {
    com.example.safekid.ui.screen.HomeScreen(
        uiState = uiState,
        onNavigateToDetail = onNavigateToDetail,
        onNavigateToActivity = onNavigateToActivity,
        onNavigateToFavorites = onNavigateToFavorites
    )
}
