package com.example.safekid.data.repository

import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.data.model.ChildDevice
import com.example.safekid.data.model.ReportSummary
import com.example.safekid.data.source.FakeDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeSafeKidRepositoryImpl private constructor() : SafeKidRepository {

    private val _childDevices = MutableStateFlow(FakeDataSource.childDevices)
    private val _activities = MutableStateFlow(FakeDataSource.activityItems)
    private val _blockedDomains = MutableStateFlow(FakeDataSource.blockedDomains)
    private val _reportSummary = MutableStateFlow(FakeDataSource.reportSummary)

    override fun getChildDevices(): Flow<List<ChildDevice>> = _childDevices.asStateFlow()
    override fun getActivities(): Flow<List<ActivityItem>> = _activities.asStateFlow()
    override fun getBlockedDomains(): Flow<List<BlockedDomainItem>> = _blockedDomains.asStateFlow()
    override fun getReportSummary(): Flow<ReportSummary> = _reportSummary.asStateFlow()

    override suspend fun toggleFavorite(activityId: String) {
        _activities.update { list ->
            list.map { item ->
                if (item.id == activityId) {
                    item.copy(isFavorite = !item.isFavorite)
                } else {
                    item
                }
            }
        }
    }

    override suspend fun addBlockedDomain(domainName: String, categoryReason: String) {
        if (domainName.isBlank()) return
        val newItem = BlockedDomainItem(
            id = "blk-${System.currentTimeMillis()}",
            domainName = domainName.trim(),
            badgeType = "Manual",
            addedTime = "Ditambahkan baru saja",
            categoryReason = categoryReason,
            securityNote = "● Aturan ditambahkan oleh orang tua"
        )
        _blockedDomains.update { listOf(newItem) + it }
    }

    override suspend fun unblockDomain(domainId: String) {
        _blockedDomains.update { list ->
            list.filterNot { it.id == domainId }
        }
    }

    override suspend fun getActivityById(id: String): ActivityItem? {
        return _activities.value.find { it.id == id }
    }

    override suspend fun searchActivities(query: String): List<ActivityItem> {
        if (query.isBlank()) return _activities.value
        return _activities.value.filter {
            it.domainName.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
        }
    }

    override suspend fun searchBlockedDomains(query: String): List<BlockedDomainItem> {
        if (query.isBlank()) return _blockedDomains.value
        return _blockedDomains.value.filter {
            it.domainName.contains(query, ignoreCase = true) ||
                    it.categoryReason.contains(query, ignoreCase = true)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: FakeSafeKidRepositoryImpl? = null

        fun getInstance(): FakeSafeKidRepositoryImpl {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FakeSafeKidRepositoryImpl().also { INSTANCE = it }
            }
        }
    }
}
