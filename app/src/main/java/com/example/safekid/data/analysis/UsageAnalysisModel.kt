package com.example.safekid.data.analysis

enum class SafetyLevel(val label: String, val colorHex: Long) {
    SAFE("Sangat Aman & Produktif", 0xFF16A34A),
    MODERATE("Wajar / Perlu Pemantauan", 0xFFEA580C),
    HIGH_RISK("Waspada Risiko Berisiko", 0xFFDC2626)
}

data class UsageCategoryShare(
    val categoryName: String,
    val durationMinutes: Int,
    val percentage: Int,
    val siteCount: Int,
    val colorHex: Long
)

data class ParentInsightRecommendation(
    val title: String,
    val description: String,
    val isWarning: Boolean = false
)

data class InternetUsageAnalysisResult(
    val totalMinutes: Int,
    val formattedTotalTime: String,
    val safetyLevel: SafetyLevel,
    val safetyScore: Int, // 0 - 100
    val topCategory: String,
    val categoryShares: List<UsageCategoryShare>,
    val peakUsageTime: String,
    val summaryText: String,
    val recommendations: List<ParentInsightRecommendation>
)
