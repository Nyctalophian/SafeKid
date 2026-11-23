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

    init {
        observeActivities()
    }

    private fun observeActivities() {
        viewModelScope.launch {
            repository.getActivities().collectLatest { list ->
                updateFilteredList(list, _uiState.value.searchQuery, _uiState.value.selectedFilterIndex)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        viewModelScope.launch {
            repository.getActivities().collectLatest { list ->
                updateFilteredList(list, query, _uiState.value.selectedFilterIndex)
            }
        }
    }

    fun selectFilter(index: Int) {
        _uiState.value = _uiState.value.copy(selectedFilterIndex = index)
        viewModelScope.launch {
            repository.getActivities().collectLatest { list ->
                updateFilteredList(list, _uiState.value.searchQuery, index)
            }
        }
    }

    private fun updateFilteredList(allList: List<ActivityItem>, query: String, filterIndex: Int) {
        val filtered = allList.filter { item ->
            val matchesQuery = item.domainName.contains(query, ignoreCase = true) ||
                    item.category.contains(query, ignoreCase = true)
            val matchesFilter = when (filterIndex) {
                1 -> item.status == ActivityStatus.PERLU_DITINJAU
                2 -> item.status == ActivityStatus.DIBLOKIR
                else -> true
            }
            matchesQuery && matchesFilter
        }
        _uiState.value = _uiState.value.copy(activities = filtered)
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
