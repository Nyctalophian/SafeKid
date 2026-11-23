package com.example.safekid.ui.filter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.data.repository.SafeKidRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FilterViewModel(
    private val repository: SafeKidRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState: StateFlow<FilterUiState> = _uiState.asStateFlow()

    init {
        observeBlockedDomains()
    }

    private fun observeBlockedDomains() {
        viewModelScope.launch {
            repository.getBlockedDomains().collectLatest { list ->
                updateFilteredList(list, _uiState.value.searchQuery)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        viewModelScope.launch {
            repository.getBlockedDomains().collectLatest { list ->
                updateFilteredList(list, query)
            }
        }
    }

    fun onNewDomainInputChange(input: String) {
        _uiState.value = _uiState.value.copy(newDomainInput = input)
    }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index)
    }

    fun addRule() {
        val domain = _uiState.value.newDomainInput
        if (domain.isNotBlank()) {
            viewModelScope.launch {
                repository.addBlockedDomain(domain)
                _uiState.value = _uiState.value.copy(newDomainInput = "")
            }
        }
    }

    fun unblockDomain(domainId: String) {
        viewModelScope.launch {
            repository.unblockDomain(domainId)
        }
    }

    private fun updateFilteredList(allList: List<BlockedDomainItem>, query: String) {
        val filtered = allList.filter {
            it.domainName.contains(query, ignoreCase = true) ||
                    it.categoryReason.contains(query, ignoreCase = true)
        }
        _uiState.value = _uiState.value.copy(blockedDomains = filtered)
    }

    companion object {
        fun factory(
            repository: SafeKidRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(FilterViewModel::class.java)) {
                    return FilterViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
