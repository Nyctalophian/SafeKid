package com.example.safekid.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.safekid.data.repository.SafeKidRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: SafeKidRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadActivity(id: String) {
        viewModelScope.launch {
            val item = repository.getActivityById(id)
            _uiState.value = _uiState.value.copy(
                activityItem = item
            )
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
            val updated = repository.getActivityById(id)
            _uiState.value = _uiState.value.copy(activityItem = updated)
        }
    }

    fun blockDomain(domainName: String) {
        viewModelScope.launch {
            repository.addBlockedDomain(domainName, "Diblokir dari Halaman Detail")
        }
    }

    companion object {
        fun factory(
            repository: SafeKidRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(DetailViewModel::class.java)) {
                    return DetailViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
