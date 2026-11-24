package com.example.safekid.data.repository

import com.example.safekid.data.alert.RiskAlertEngine
import com.example.safekid.data.filter.DomainFilterEngine
import com.example.safekid.data.filter.DomainFilterResult
import com.example.safekid.data.filter.DomainStatus
import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.data.model.ChildDevice
import com.example.safekid.data.model.NotificationItem
import com.example.safekid.data.model.NotificationSeverity
import com.example.safekid.data.model.NotificationType
import com.example.safekid.data.model.ReportSummary
import com.example.safekid.data.source.FakeDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class FakeSafeKidRepositoryImpl private constructor() : SafeKidRepository {

    private val _childDevices = MutableStateFlow(FakeDataSource.childDevices)
    private val _activities = MutableStateFlow(FakeDataSource.activityItems)
    private val _blockedDomains = MutableStateFlow(FakeDataSource.blockedDomains)
    private val _reportSummary = MutableStateFlow(FakeDataSource.reportSummary)
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())

    override fun getChildDevices(): Flow<List<ChildDevice>> = _childDevices.asStateFlow()
    override fun getActivities(): Flow<List<ActivityItem>> = _activities.asStateFlow()
    override fun getBlockedDomains(): Flow<List<BlockedDomainItem>> = _blockedDomains.asStateFlow()
    override fun getReportSummary(): Flow<ReportSummary> = _reportSummary.asStateFlow()
    override fun getNotifications(): Flow<List<NotificationItem>> = _notifications.asStateFlow()

    override suspend fun toggleFavorite(activityId: String) {
        _activities.update { list ->
            list.map { item ->
                if (item.id == activityId) item.copy(isFavorite = !item.isFavorite) else item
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

    override suspend fun evaluateAndRecordDomain(domainInput: String): DomainFilterResult {
        val customBlockedDomains = _blockedDomains.value.map { it.domainName }.toSet()
        val result = DomainFilterEngine.evaluate(
            domainInput = domainInput,
            customBlockedDomains = customBlockedDomains
        )
        val now = SimpleDateFormat("HH:mm • dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
        val activity = ActivityItem(
            id = "domain-check-${UUID.randomUUID()}",
            domainName = result.domain.ifBlank { domainInput.trim() },
            timestamp = "Demo • $now",
            duration = "Pemeriksaan wali",
            category = when (result.status) {
                DomainStatus.ALLOWED -> "Aturan izin"
                DomainStatus.BLOCKED -> "Aturan blokir"
                DomainStatus.REVIEW -> "Perlu ditinjau"
            },
            status = when (result.status) {
                DomainStatus.ALLOWED -> ActivityStatus.DIZINKAN
                DomainStatus.BLOCKED -> ActivityStatus.DIBLOKIR
                DomainStatus.REVIEW -> ActivityStatus.PERLU_DITINJAU
            },
            details = "Pemeriksaan manual demo dari wali. Ini bukan aktivitas jaringan yang terdeteksi dari perangkat anak.\n${result.reason}"
        )

        _activities.update { listOf(activity) + it }

        RiskAlertEngine.evaluateActivity(activity, customBlockedDomains)
            .notification
            ?.let { notification -> _notifications.update { listOf(notification) + it } }

        return result
    }

    override suspend fun markNotificationAsRead(notificationId: String) {
        _notifications.update { list ->
            list.map { if (it.id == notificationId) it.copy(isRead = true) else it }
        }
    }

    override suspend fun markAllNotificationsAsRead() {
        _notifications.update { list ->
            list.map { it.copy(isRead = true) }
        }
    }

    override suspend fun simulateRiskyActivity(isBlocked: Boolean) {
        val nowId = "act-${UUID.randomUUID()}"
        val now = SimpleDateFormat("HH:mm • dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
        val timestamp = "Simulasi • $now"
        val domain = if (isBlocked) "fake-casino.com" else "unknown-download-hub.xyz"
        val customBlocked = _blockedDomains.value.map { it.domainName }.toSet()
        val result = DomainFilterEngine.evaluate(domain, customBlockedDomains = customBlocked)
        val status = when (result.status) {
            DomainStatus.ALLOWED -> ActivityStatus.DIZINKAN
            DomainStatus.BLOCKED -> ActivityStatus.DIBLOKIR
            DomainStatus.REVIEW -> ActivityStatus.PERLU_DITINJAU
        }
        val simulatedActivity = ActivityItem(
            id = nowId,
            domainName = result.domain,
            timestamp = timestamp,
            duration = "Aktivitas simulasi",
            category = when (status) {
                ActivityStatus.DIZINKAN -> "Aturan izin"
                ActivityStatus.DIBLOKIR -> "Aturan blokir"
                ActivityStatus.PERLU_DITINJAU -> "Belum terdaftar"
            },
            status = status,
            details = "Simulasi demo: ${result.reason}"
        )

        _activities.update { listOf(simulatedActivity) + it }

        val evaluation = RiskAlertEngine.evaluateActivity(simulatedActivity, customBlocked)
        evaluation.notification?.let { newNotif ->
            _notifications.update { listOf(newNotif) + it }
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
