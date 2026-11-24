package com.example.safekid.data.repository

import com.example.safekid.data.alert.RiskAlertEngine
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

class FakeSafeKidRepositoryImpl private constructor() : SafeKidRepository {

    private val _childDevices = MutableStateFlow(FakeDataSource.childDevices)
    private val _activities = MutableStateFlow(FakeDataSource.activityItems)
    private val _blockedDomains = MutableStateFlow(FakeDataSource.blockedDomains)
    private val _reportSummary = MutableStateFlow(FakeDataSource.reportSummary)
    private val _notifications = MutableStateFlow(
        listOf(
            NotificationItem(
                id = "notif-info-sync",
                title = "Penyinkronan Perangkat Berhasil",
                timestamp = "Hari ini • Otomatis",
                message = "Data riwayat penjelajahan dari perangkat anak telah diperbarui.",
                type = NotificationType.INFORMASI,
                severity = NotificationSeverity.SELESAI,
                statusLabel = "Selesai",
                isRead = true
            )
        )
    )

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
        val nowId = "act-${System.currentTimeMillis()}"
        val simulatedActivity = if (isBlocked) {
            ActivityItem(
                id = nowId,
                domainName = "top-casino-game.net",
                timestamp = "Baru saja • Hari ini",
                duration = "Percobaan Akses",
                category = "Judi / Konten Dewasa",
                status = ActivityStatus.DIBLOKIR,
                details = "Akses ke situs judi online dicegah secara otomatis oleh sistem penyaringan SafeKid."
            )
        } else {
            ActivityItem(
                id = nowId,
                domainName = "unknown-download-hub.xyz",
                timestamp = "Baru saja • Hari ini",
                duration = "2 menit",
                category = "Belum Terdaftar",
                status = ActivityStatus.PERLU_DITINJAU,
                details = "Terdeteksi unduhan berkas instalasi dari situs yang belum diverifikasi."
            )
        }

        _activities.update { listOf(simulatedActivity) + it }

        val customBlocked = _blockedDomains.value.map { it.domainName }.toSet()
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