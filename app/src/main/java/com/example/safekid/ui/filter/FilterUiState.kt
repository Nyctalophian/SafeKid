package com.example.safekid.ui.filter

import com.example.safekid.data.filter.DomainFilterResult
import com.example.safekid.data.model.BlockedDomainItem

data class FilterUiState(
    val blockedDomains: List<BlockedDomainItem> = emptyList(),
    val allowedDomains: List<BlockedDomainItem> = emptyList(),
    val searchQuery: String = "",
    val newDomainInput: String = "",
    val selectedTab: Int = 0,
    val domainCheckInput: String = "",
    val domainCheckResult: DomainFilterResult? = null,
    val isCheckingDomain: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
