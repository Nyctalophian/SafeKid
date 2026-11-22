package com.example.safekid.data.model

data class DailyUsage(
    val day: String, // "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
    val hours: Float
)

data class ReportSummary(
    val period: String,
    val totalDuration: String,
    val durationChange: String,
    val dailyAverage: String,
    val alertCount: Int,
    val reviewedAlerts: Int,
    val blockedAlerts: Int,
    val primaryFocus: String,
    val primaryFocusPercentage: Int,
    val dailyUsages: List<DailyUsage>
)
