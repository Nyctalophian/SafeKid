package com.example.safekid.ui.filter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.safekid.data.filter.DomainFilterEngine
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

    private val _uiState = MutableStateFlow(
        FilterUiState(allowedDomains = buildDefaultAllowedItems())
    )
    val uiState: StateFlow<FilterUiState> = _uiState.asStateFlow()

    /** Salinan penuh daftar blokir dari repository (sebelum difilter pencarian). */
    private var allBlockedDomains: List<BlockedDomainItem> = emptyList()

    init {
        observeBlockedDomains()
    }

    private fun observeBlockedDomains() {
        viewModelScope.launch {
            repository.getBlockedDomains().collectLatest { list ->
                allBlockedDomains = list
                _uiState.value = _uiState.value.copy(
                    blockedDomains = filterList(list, _uiState.value.searchQuery),
                    // Aturan berubah -> hasil pemeriksaan yang sudah tampil ikut diperbarui.
                    domainCheckResult = _uiState.value.domainCheckResult?.let { evaluateCurrentInput() }
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            blockedDomains = filterList(allBlockedDomains, query)
        )
    }

    fun onNewDomainInputChange(input: String) {
        _uiState.value = _uiState.value.copy(
            newDomainInput = input,
            errorMessage = null
        )
    }

    fun onDomainCheckInputChange(input: String) {
        _uiState.value = _uiState.value.copy(
            domainCheckInput = input,
            domainCheckResult = null
        )
    }

    fun checkDomain() {
        val domainInput = _uiState.value.domainCheckInput
        if (domainInput.isBlank() || _uiState.value.isCheckingDomain) return

        _uiState.value = _uiState.value.copy(isCheckingDomain = true, domainCheckResult = null)
        viewModelScope.launch {
            val result = repository.evaluateAndRecordDomain(domainInput)
            val currentState = _uiState.value
            _uiState.value = currentState.copy(
                domainCheckResult = result.takeIf { currentState.domainCheckInput == domainInput },
                isCheckingDomain = false
            )
        }
    }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index)
    }

    fun addRule() {
        val input = _uiState.value.newDomainInput
        val domain = DomainFilterEngine.normalize(input)

        if (domain == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Format domain tidak valid. Contoh: example.com"
            )
            return
        }

        val alreadyBlocked = allBlockedDomains.any {
            DomainFilterEngine.normalize(it.domainName) == domain
        }
        if (alreadyBlocked) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "$domain sudah ada di daftar blokir."
            )
            return
        }

        viewModelScope.launch {
            repository.addBlockedDomain(domain)
            _uiState.value = _uiState.value.copy(
                newDomainInput = "",
                errorMessage = null
            )
        }
    }

    fun unblockDomain(domainId: String) {
        viewModelScope.launch {
            repository.unblockDomain(domainId)
        }
    }

    private fun evaluateCurrentInput() = DomainFilterEngine.evaluate(
        domainInput = _uiState.value.domainCheckInput,
        customBlockedDomains = allBlockedDomains.map { it.domainName }.toSet()
    )

    private fun filterList(
        list: List<BlockedDomainItem>,
        query: String
    ): List<BlockedDomainItem> {
        val q = query.trim()
        if (q.isEmpty()) return list
        return list.filter {
            it.domainName.contains(q, ignoreCase = true) ||
                    it.categoryReason.contains(q, ignoreCase = true)
        }
    }

    companion object {
        private fun buildDefaultAllowedItems(): List<BlockedDomainItem> =
            DomainFilterEngine.defaultAllowedDomains.sorted().map { domain ->
                BlockedDomainItem(
                    id = "allow-$domain",
                    domainName = domain,
                    badgeType = "Bawaan",
                    addedTime = "Aturan bawaan",
                    categoryReason = "Daftar situs aman",
                    isBlocked = false
                )
            }

        fun factory(
            repository: SafeKidRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    if (modelClass.isAssignableFrom(FilterViewModel::class.java)) {
                        return FilterViewModel(repository) as T
                    }

                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
