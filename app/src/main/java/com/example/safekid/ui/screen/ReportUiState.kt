package com.example.safekid.ui.screen

import com.example.safekid.data.model.ReportSummary

data class ReportUiState(
    val reportSummary: ReportSummary? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
