package com.example.safekid.ui.filter

import com.example.safekid.data.model.BlockedDomainItem

data class FilterUiState(
    val blockedDomains: List<BlockedDomainItem> = emptyList(),
    val searchQuery: String = "",
    val newDomainInput: String = "",
    val selectedTab: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
