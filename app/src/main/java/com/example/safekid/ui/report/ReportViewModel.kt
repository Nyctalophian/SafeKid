package com.example.safekid.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.safekid.data.analysis.InternetUsageAnalyzer
import com.example.safekid.data.repository.SafeKidRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReportViewModel(
    private val repository: SafeKidRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            repository.getReportSummary().collectLatest { summary ->
                _uiState.value = _uiState.value.copy(
                    reportSummary = summary
                )
            }
        }
        viewModelScope.launch {
            repository.getActivities().collectLatest { activities ->
                val analysis = InternetUsageAnalyzer.analyze(activities)
                _uiState.value = _uiState.value.copy(
                    usageAnalysis = analysis
                )
            }
        }
    }

    companion object {
        fun factory(
            repository: SafeKidRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ReportViewModel::class.java)) {
                    return ReportViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
