package com.example.safekid.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.safekid.data.alert.RiskAlertEngine
import com.example.safekid.data.filter.DomainFilterEngine
import com.example.safekid.data.filter.DomainFilterResult
import com.example.safekid.data.filter.DomainStatus
import com.example.safekid.data.local.SafeKidDatabase
import com.example.safekid.data.local.mapper.toEntity
import com.example.safekid.data.local.mapper.toModel
import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.data.model.ChildDevice
import com.example.safekid.data.model.NotificationItem
import com.example.safekid.data.model.NotificationType
import com.example.safekid.data.model.ReportSummary
import com.example.safekid.data.source.FakeDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

/**
 * Implementasi [SafeKidRepository] yang menyimpan data ke database lokal (Room / SQLite),
 * sehingga data tetap ada setelah aplikasi ditutup.
 */
class RoomSafeKidRepositoryImpl(
    private val db: SafeKidDatabase
) : SafeKidRepository {

    private val deviceDao = db.childDeviceDao()
    private val activityDao = db.activityDao()
    private val blockedDao = db.blockedDomainDao()
    private val notificationDao = db.notificationDao()

    /** Stempel waktu yang selalu naik, supaya urutan "terbaru dulu" konsisten walau insert berdekatan. */
    private val lastStamp = AtomicLong(0L)
    private fun nextStamp(): Long =
        lastStamp.updateAndGet { previous -> maxOf(previous + 1, System.currentTimeMillis()) }

    override fun getChildDevices(): Flow<List<ChildDevice>> =
        deviceDao.observeAll().map { list -> list.map { it.toModel() } }

    override fun getActivities(): Flow<List<ActivityItem>> =
        activityDao.observeAll().map { list -> list.map { it.toModel() } }

    override fun getBlockedDomains(): Flow<List<BlockedDomainItem>> =
        blockedDao.observeAll().map { list -> list.map { it.toModel() } }

    override fun getNotifications(): Flow<List<NotificationItem>> =
        notificationDao.observeAll().map { list -> list.map { it.toModel() } }

    /**
     * Ringkasan laporan. Jumlah peringatan dihitung dari data nyata di database;
     * bagian lain (periode, durasi, grafik harian) masih memakai nilai awal karena aplikasi
     * belum punya sumber data durasi penggunaan yang sebenarnya.
     */
    override fun getReportSummary(): Flow<ReportSummary> =
        combine(activityDao.observeAll(), notificationDao.observeAll()) { activities, notifications ->
            val alerts = notifications.filter { it.type == NotificationType.PERINGATAN }
            FakeDataSource.reportSummary.copy(
                alertCount = alerts.size,
                reviewedAlerts = alerts.count { it.isRead },
                blockedAlerts = activities.count { it.status == ActivityStatus.DIBLOKIR }
            )
        }

    override suspend fun toggleFavorite(activityId: String) {
        activityDao.toggleFavorite(activityId)
    }

    override suspend fun addBlockedDomain(domainName: String, categoryReason: String) {
        val name = domainName.trim()
        if (name.isBlank()) return

        db.withTransaction {
            // Cegah aturan ganda (mis. menekan "Blokir" dua kali dari halaman detail).
            val key = ruleKey(name)
            if (blockedDao.getAll().any { ruleKey(it.domainName) == key }) return@withTransaction

            val newItem = BlockedDomainItem(
                id = "blk-${UUID.randomUUID()}",
                domainName = name,
                badgeType = "Manual",
                addedTime = "Ditambahkan baru saja",
                categoryReason = categoryReason,
                securityNote = "● Aturan ditambahkan oleh orang tua"
            )
            blockedDao.insert(newItem.toEntity(createdAt = nextStamp()))
        }
    }

    override suspend fun unblockDomain(domainId: String) {
        blockedDao.deleteById(domainId)
    }

    override suspend fun getActivityById(id: String): ActivityItem? =
        activityDao.getById(id)?.toModel()

    override suspend fun searchActivities(query: String): List<ActivityItem> {
        val entities = if (query.isBlank()) activityDao.getAll() else activityDao.search(escapeLike(query.trim()))
        return entities.map { it.toModel() }
    }

    override suspend fun searchBlockedDomains(query: String): List<BlockedDomainItem> {
        val entities = if (query.isBlank()) blockedDao.getAll() else blockedDao.search(escapeLike(query.trim()))
        return entities.map { it.toModel() }
    }

    override suspend fun evaluateAndRecordDomain(domainInput: String): DomainFilterResult {
        val customBlockedDomains = blockedDao.getAll().map { it.domainName }.toSet()
        val result = DomainFilterEngine.evaluate(
            domainInput = domainInput,
            customBlockedDomains = customBlockedDomains
        )
        val activity = ActivityItem(
            id = "domain-check-${UUID.randomUUID()}",
            domainName = result.domain.ifBlank { domainInput.trim() },
            timestamp = "Demo • ${nowLabel()}",
            duration = "Pemeriksaan wali",
            category = when (result.status) {
                DomainStatus.ALLOWED -> "Aturan izin"
                DomainStatus.BLOCKED -> "Aturan blokir"
                DomainStatus.REVIEW -> "Perlu ditinjau"
            },
            status = result.status.toActivityStatus(),
            details = "Pemeriksaan manual demo dari wali. Ini bukan aktivitas jaringan yang terdeteksi dari perangkat anak.\n${result.reason}"
        )

        recordActivityWithAlert(activity, customBlockedDomains)
        return result
    }

    override suspend fun markNotificationAsRead(notificationId: String) {
        notificationDao.markAsRead(notificationId)
    }

    override suspend fun markAllNotificationsAsRead() {
        notificationDao.markAllAsRead()
    }

    override suspend fun simulateRiskyActivity(isBlocked: Boolean) {
        val domain = if (isBlocked) "fake-casino.com" else "unknown-download-hub.xyz"
        val customBlocked = blockedDao.getAll().map { it.domainName }.toSet()
        val result = DomainFilterEngine.evaluate(domain, customBlockedDomains = customBlocked)
        val status = result.status.toActivityStatus()

        val simulatedActivity = ActivityItem(
            id = "act-${UUID.randomUUID()}",
            domainName = result.domain,
            timestamp = "Simulasi • ${nowLabel()}",
            duration = "Aktivitas simulasi",
            category = when (status) {
                ActivityStatus.DIZINKAN -> "Aturan izin"
                ActivityStatus.DIBLOKIR -> "Aturan blokir"
                ActivityStatus.PERLU_DITINJAU -> "Belum terdaftar"
            },
            status = status,
            details = "Simulasi demo: ${result.reason}"
        )

        recordActivityWithAlert(simulatedActivity, customBlocked)
    }

    /** Menyimpan aktivitas dan (jika berisiko) notifikasinya dalam satu transaksi. */
    private suspend fun recordActivityWithAlert(
        activity: ActivityItem,
        customBlockedDomains: Set<String>
    ) {
        db.withTransaction {
            activityDao.insert(activity.toEntity(createdAt = nextStamp()))
            RiskAlertEngine.evaluateActivity(activity, customBlockedDomains)
                .notification
                ?.let { notificationDao.insert(it.toEntity(createdAt = nextStamp())) }
        }
    }

    private fun DomainStatus.toActivityStatus(): ActivityStatus = when (this) {
        DomainStatus.ALLOWED -> ActivityStatus.DIZINKAN
        DomainStatus.BLOCKED -> ActivityStatus.DIBLOKIR
        DomainStatus.REVIEW -> ActivityStatus.PERLU_DITINJAU
    }

    private fun nowLabel(): String =
        SimpleDateFormat("HH:mm • dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())

    private fun ruleKey(domain: String): String =
        DomainFilterEngine.normalize(domain) ?: domain.trim().lowercase()

    /** Escape karakter khusus LIKE agar pencarian "50%" atau "a_b" dianggap teks biasa. */
    private fun escapeLike(query: String): String =
        query.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")

    companion object {
        @Volatile
        private var INSTANCE: RoomSafeKidRepositoryImpl? = null

        fun getInstance(context: Context): RoomSafeKidRepositoryImpl {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: RoomSafeKidRepositoryImpl(
                    SafeKidDatabase.getInstance(context)
                ).also { INSTANCE = it }
            }
        }
    }
}
