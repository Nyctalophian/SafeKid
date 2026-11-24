package com.example.safekid.data.alert

import com.example.safekid.data.filter.DomainFilterEngine
import com.example.safekid.data.filter.DomainStatus
import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.NotificationItem
import com.example.safekid.data.model.NotificationSeverity
import com.example.safekid.data.model.NotificationType

data class RiskEvaluationResult(
    val isRisky: Boolean,
    val notification: NotificationItem? = null,
    val reason: String
)

object RiskAlertEngine {

    /**
     * Mengevaluasi satu catatan domain menggunakan aturan risiko yang dikonfigurasi.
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

        // Kriteria 1: Aktivitas diblokir langsung oleh aturan / filter
        if (filterResult.status == DomainStatus.BLOCKED) {
            val reasonText = if (activity.details.isNotBlank()) {
                activity.details
            } else {
                "${activity.domainName} cocok dengan aturan blokir SafeKid. ${filterResult.reason}"
            }

            val notification = NotificationItem(
                id = "notif-blk-${activity.id}",
                title = "Domain Cocok dengan Aturan Blokir",
                domainName = activity.domainName,
                timestamp = activity.timestamp,
                message = reasonText,
                type = NotificationType.PERINGATAN,
                severity = NotificationSeverity.DICEGAH,
                statusLabel = "Diblokir oleh aturan",
                actionLabel = "Lihat Hasil Evaluasi",
                isRead = false,
                relatedActivityId = activity.id
            )
            return RiskEvaluationResult(
                isRisky = true,
                notification = notification,
                reason = reasonText
            )
        }

        // Kriteria 2: Aktivitas perlu ditinjau menurut aturan domain yang sama.
        if (filterResult.status == DomainStatus.REVIEW) {
            val reasonText = when {
                activity.details.isNotBlank() -> activity.details
                else -> filterResult.reason
            }

            val notification = NotificationItem(
                id = "notif-rev-${activity.id}",
                title = "Domain Perlu Ditinjau",
                domainName = activity.domainName,
                timestamp = activity.timestamp,
                message = reasonText,
                type = NotificationType.PERINGATAN,
                severity = NotificationSeverity.PERLU_DITINJAU,
                statusLabel = "Perlu Ditinjau",
                actionLabel = "Lihat Hasil Pemeriksaan",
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
