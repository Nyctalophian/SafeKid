package com.example.safekid.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus
import com.example.safekid.data.repository.SafeKidRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ActivityViewModel(
    private val repository: SafeKidRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    private var allActivities: List<ActivityItem> = emptyList()

    init {
        observeActivities()
    }

    private fun observeActivities() {
        viewModelScope.launch {
            repository.getActivities().collectLatest { list ->
                allActivities = list
                updateFilteredList()
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        updateFilteredList()
    }

    fun selectFilter(index: Int) {
        _uiState.value = _uiState.value.copy(selectedFilterIndex = index)
        updateFilteredList()
    }

    private fun updateFilteredList() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            activities = filterActivities(
                activities = allActivities,
                searchQuery = currentState.searchQuery,
                filterIndex = currentState.selectedFilterIndex
            ),
            totalCount = allActivities.size,
            reviewCount = allActivities.count { it.status == ActivityStatus.PERLU_DITINJAU },
            blockedCount = allActivities.count { it.status == ActivityStatus.DIBLOKIR }
        )
    }

    fun toggleFavorite(activityId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(activityId)
        }
    }

    companion object {
        fun factory(
            repository: SafeKidRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ActivityViewModel::class.java)) {
                    return ActivityViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
