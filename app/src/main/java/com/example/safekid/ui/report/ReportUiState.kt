package com.example.safekid.ui.report

import com.example.safekid.data.analysis.InternetUsageAnalysisResult
import com.example.safekid.data.model.ReportSummary

data class ReportUiState(
    val reportSummary: ReportSummary? = null,
    val usageAnalysis: InternetUsageAnalysisResult? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
