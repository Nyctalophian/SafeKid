package com.example.safekid.data.alert

import com.example.safekid.data.filter.DomainFilterEngine
import com.example.safekid.data.filter.DomainStatus
import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus
import com.example.safekid.data.model.NotificationItem
import com.example.safekid.data.model.NotificationSeverity
import com.example.safekid.data.model.NotificationType

data class RiskEvaluationResult(
    val isRisky: Boolean,
    val notification: NotificationItem? = null,
    val reason: String
)

object RiskAlertEngine {

    private val highRiskKeywords = listOf(
        "casino", "judi", "togel", "gambling", "porn", "adult", "bokep", "xxx",
        "phishing", "malware", "hack", "download-hub", "unknown-download"
    )

    /**
     * Memeriksa satu aktivitas internet berdasarkan indikator dan aturan risiko.
     * Mengikuti alur Flowchart 2.2.4:
     * 1. Cek ketersediaan data aktivitas.
     * 2. Evaluasi indikator & aturan risiko (status DIBLOKIR, PERLU_DITINJAU, atau hasil DomainFilterEngine).
     * 3. Jika memenuhi kriteria risiko -> buat objek NotificationItem berisi jenis aktivitas & alasan.
     */
    fun evaluateActivity(
        activity: ActivityItem,
        customBlockedDomains: Set<String> = emptySet()
    ): RiskEvaluationResult {
        val domainLower = activity.domainName.trim().lowercase()
        if (domainLower.isBlank()) {
            return RiskEvaluationResult(
                isRisky = false,
                reason = "Data domain kosong, tidak ada aktivitas untuk diperiksa."
            )
        }

        val filterResult = DomainFilterEngine.evaluate(
            domainInput = domainLower,
            customBlockedDomains = customBlockedDomains
        )

        val matchedKeyword = highRiskKeywords.firstOrNull { domainLower.contains(it) }

        // Kriteria 1: Aktivitas diblokir langsung oleh aturan / filter
        if (activity.status == ActivityStatus.DIBLOKIR || filterResult.status == DomainStatus.BLOCKED) {
            val reasonText = if (activity.details.isNotBlank()) {
                activity.details
            } else {
                "Akses ke ${activity.domainName} (${activity.category}) dicegah otomatis oleh sistem penyaringan SafeKid."
            }

            val notification = NotificationItem(
                id = "notif-blk-${activity.id}",
                title = "Upaya Akses Situs Diblokir",
                domainName = activity.domainName,
                timestamp = activity.timestamp,
                message = reasonText,
                type = NotificationType.PERINGATAN,
                severity = NotificationSeverity.DICEGAH,
                statusLabel = "Dicegah",
                actionLabel = "Lihat Detail Aktivitas",
                isRead = false,
                relatedActivityId = activity.id
            )
            return RiskEvaluationResult(
                isRisky = true,
                notification = notification,
                reason = reasonText
            )
        }

        // Kriteria 2: Aktivitas perlu ditinjau atau mengandung kata kunci berisiko
        if (activity.status == ActivityStatus.PERLU_DITINJAU ||
            filterResult.status == DomainStatus.REVIEW ||
            matchedKeyword != null
        ) {
            val reasonText = when {
                activity.details.isNotBlank() -> activity.details
                matchedKeyword != null ->
                    "Terdeteksi domain mencurigakan yang mengandung kata kunci \"$matchedKeyword\" dan belum diverifikasi."
                else -> filterResult.reason
            }

            val notification = NotificationItem(
                id = "notif-rev-${activity.id}",
                title = "Domain Baru Memerlukan Peninjauan",
                domainName = activity.domainName,
                timestamp = activity.timestamp,
                message = reasonText,
                type = NotificationType.PERINGATAN,
                severity = NotificationSeverity.PERLU_DITINJAU,
                statusLabel = "Perlu Ditinjau",
                actionLabel = "Tinjau Sekarang",
                isRead = false,
                relatedActivityId = activity.id
            )
            return RiskEvaluationResult(
                isRisky = true,
                notification = notification,
                reason = reasonText
            )
        }

        // Tidak memenuhi kriteria risiko -> tidak membuat peringatan
        return RiskEvaluationResult(
            isRisky = false,
            notification = null,
            reason = "Aktivitas pada ${activity.domainName} aman dan tidak memenuhi kriteria risiko."
        )
    }

    /**
     * Memeriksa seluruh daftar aktivitas internet dan menghasilkan daftar peringatan.
     */
    fun generateAlertsFromActivities(
        activities: List<ActivityItem>,
        customBlockedDomains: Set<String> = emptySet()
    ): List<NotificationItem> {
        if (activities.isEmpty()) return emptyList()
        return activities.mapNotNull { activity ->
            evaluateActivity(activity, customBlockedDomains).notification
        }
    }
}