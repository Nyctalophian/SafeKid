package com.example.safekid.data.analysis

import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus

object InternetUsageAnalyzer {

    fun analyze(activities: List<ActivityItem>): InternetUsageAnalysisResult {
        if (activities.isEmpty()) {
            return InternetUsageAnalysisResult(
                totalMinutes = 0,
                formattedTotalTime = "0j 0m",
                safetyLevel = SafetyLevel.SAFE,
                safetyScore = 100,
                topCategory = "Belum Ada Data",
                categoryShares = emptyList(),
                peakUsageTime = "Belum Ada Aktivitas",
                summaryText = "Belum ada riwayat aktivitas internet yang tercatat. Sistem SafeKid aktif memantau.",
                recommendations = listOf(
                    ParentInsightRecommendation(
                        title = "Pantau Aktivitas Awal",
                        description = "Gunakan tombol simulasi di halaman Notifikasi atau tambahkan aturan domain untuk menguji sistem.",
                        isWarning = false
                    )
                )
            )
        }

        var totalMinutes = 0
        val categoryMinutes = mutableMapOf<String, Int>()
        val categorySiteCount = mutableMapOf<String, Int>()
        var riskyCount = 0
        var blockedCount = 0

        activities.forEach { item ->
            val minutes = parseDurationToMinutes(item.duration)
            totalMinutes += minutes

            val catKey = mapCategoryName(item.category, item.domainName)
            categoryMinutes[catKey] = (categoryMinutes[catKey] ?: 0) + minutes
            categorySiteCount[catKey] = (categorySiteCount[catKey] ?: 0) + 1

            if (item.status == ActivityStatus.PERLU_DITINJAU) riskyCount++
            if (item.status == ActivityStatus.DIBLOKIR) blockedCount++
        }

        val safeTotalMinutes = if (totalMinutes == 0) 1 else totalMinutes

        // Group category shares
        val categoryShares = categoryMinutes.map { (catName, mins) ->
            val percentage = ((mins.toFloat() / safeTotalMinutes.toFloat()) * 100).toInt()
            UsageCategoryShare(
                categoryName = catName,
                durationMinutes = mins,
                percentage = percentage.coerceAtLeast(1),
                siteCount = categorySiteCount[catName] ?: 1,
                colorHex = getCategoryColor(catName)
            )
        }.sortedByDescending { it.durationMinutes }

        val topCategory = categoryShares.firstOrNull()?.categoryName ?: "Umum"

        // Calculate Safety Score (Base 100)
        var score = 100
        score -= (riskyCount * 20)
        score -= (blockedCount * 25)
        val finalScore = score.coerceIn(0, 100)

        val safetyLevel = when {
            finalScore >= 80 -> SafetyLevel.SAFE
            finalScore >= 50 -> SafetyLevel.MODERATE
            else -> SafetyLevel.HIGH_RISK
        }

        // Formulate human narrative summary
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        val timeFormatted = if (hours > 0) "${hours}j ${mins}m" else "${mins}m"

        val summaryText = buildString {
            append("Dalam periode ini, total durasi penggunaan internet anak tercatat $timeFormatted dari ${activities.size} akses situs. ")
            append("Aktivitas anak paling dominan pada kategori '$topCategory' (${categoryShares.firstOrNull()?.percentage ?: 0}%). ")
            if (riskyCount > 0 || blockedCount > 0) {
                append("Terdeteksi $riskyCount akses berisiko dan $blockedCount upaya akses diblokir yang memerlukan perhatian orang tua.")
            } else {
                append("Penggunaan internet berada dalam batas wajar dan aman tanpa indikasi bahaya yang signifikan.")
            }
        }

        // Generate Parent Recommendations
        val recs = mutableListOf<ParentInsightRecommendation>()

        if (riskyCount > 0) {
            recs.add(
                ParentInsightRecommendation(
                    title = "Tinjau Domain Berisiko ($riskyCount situs)",
                    description = "Terdapat upaya akses situs dari sumber tidak dikenal. Periksa menu Notifikasi/Aktivitas untuk memblokir jika diperlukan.",
                    isWarning = true
                )
            )
        }

        val gameShare = categoryShares.find { it.categoryName == "Game & Hiburan" }
        if (gameShare != null && gameShare.percentage > 40) {
            recs.add(
                ParentInsightRecommendation(
                    title = "Atur Batas Waktu Game (${gameShare.percentage}% aktivitas)",
                    description = "Porsi penggunaan aplikasi game cukup tinggi. Sebaiknya diskusikan jeda istirahat 30 menit sebelum tidur.",
                    isWarning = false
                )
            )
        }

        val eduShare = categoryShares.find { it.categoryName == "Edukasi & Belajar" }
        if (eduShare != null && eduShare.percentage > 30) {
            recs.add(
                ParentInsightRecommendation(
                    title = "Apresiasi Kegiatan Belajar",
                    description = "Anak memanfaatkan internet secara produktif untuk materi sekolah dan edukasi (${eduShare.percentage}%).",
                    isWarning = false
                )
            )
        }

        if (recs.isEmpty()) {
            recs.add(
                ParentInsightRecommendation(
                    title = "Pertahankan Pola Pemantauan",
                    description = "Kondisi penggunaan internet anak terkendali dengan baik. Tetap aktifkan fitur proteksi DNS SafeKid.",
                    isWarning = false
                )
            )
        }

        return InternetUsageAnalysisResult(
            totalMinutes = totalMinutes,
            formattedTotalTime = timeFormatted,
            safetyLevel = safetyLevel,
            safetyScore = finalScore,
            topCategory = topCategory,
            categoryShares = categoryShares,
            peakUsageTime = "Pagi & Siang Hari (08:00 - 14:00)",
            summaryText = summaryText,
            recommendations = recs
        )
    }

    private fun parseDurationToMinutes(durationStr: String): Int {
        val trimmed = durationStr.lowercase().trim()
        if (trimmed.contains("percobaan") || trimmed.contains("blokir")) return 1

        var mins = 0
        if (trimmed.contains("j")) {
            val h = trimmed.substringBefore("j").trim().toIntOrNull() ?: 0
            mins += h * 60
            val rest = trimmed.substringAfter("j").replace("m", "").replace("mnt", "").trim()
            mins += rest.toIntOrNull() ?: 0
        } else if (trimmed.contains("mnt") || trimmed.contains("m")) {
            val m = trimmed.replace("mnt", "").replace("m", "").trim().toIntOrNull() ?: 0
            mins += m
        } else {
            mins = 15 // Default fallback estimation
        }
        return mins.coerceAtLeast(1)
    }

    private fun mapCategoryName(category: String, domain: String): String {
        return when {
            category.contains("Edukasi", ignoreCase = true) || domain.contains("brainly") || domain.contains("wikipedia") -> "Edukasi & Belajar"
            category.contains("Game", ignoreCase = true) || domain.contains("roblox") -> "Game & Hiburan"
            domain.contains("youtube") || category.contains("Video", ignoreCase = true) -> "Video & Media"
            category.contains("Sumber tidak dikenal", ignoreCase = true) || category.contains("Judi", ignoreCase = true) -> "Berisiko / Dibatasi"
            else -> "Lainnya"
        }
    }

    private fun getCategoryColor(categoryName: String): Long {
        return when (categoryName) {
            "Edukasi & Belajar" -> 0xFF2563EB // Blue
            "Game & Hiburan" -> 0xFF0D9488 // Teal
            "Video & Media" -> 0xFF8B5CF6 // Purple
            "Berisiko / Dibatasi" -> 0xFFDC2626 // Red
            else -> 0xFF64748B // Gray
        }
    }
}
