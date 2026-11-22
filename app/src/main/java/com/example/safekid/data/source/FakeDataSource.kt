package com.example.safekid.data.source

import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.data.model.ChildDevice
import com.example.safekid.data.model.DailyUsage
import com.example.safekid.data.model.ReportSummary

object FakeDataSource {

    val childDevices = listOf(
        ChildDevice(
            id = "1",
            childName = "Agus",
            deviceName = "Galaxy Tab A",
            isActive = true,
            lastSyncMinutesAgo = 2,
            age = 10
        ),
        ChildDevice(
            id = "2",
            childName = "Rian",
            deviceName = "Samsung A14",
            isActive = true,
            lastSyncMinutesAgo = 5,
            age = 8
        )
    )

    // Data dummy dihilangkan, dimulai dalam kondisi kosong
    val activityItems: List<ActivityItem> = emptyList()

    // Data dummy dihilangkan, dimulai dalam kondisi kosong
    val blockedDomains: List<BlockedDomainItem> = emptyList()

    // Data summary dalam kondisi netral / kosong
    val reportSummary = ReportSummary(
        period = "18 – 24 Okt 2024",
        totalDuration = "0j 0m",
        durationChange = "0% vs mg lalu",
        dailyAverage = "Rata-rata 0 jam 00 mnt/hari",
        alertCount = 0,
        reviewedAlerts = 0,
        blockedAlerts = 0,
        primaryFocus = "Belum Ada Data",
        primaryFocusPercentage = 0,
        dailyUsages = listOf(
            DailyUsage("Sen", 0f),
            DailyUsage("Sel", 0f),
            DailyUsage("Rab", 0f),
            DailyUsage("Kam", 0f),
            DailyUsage("Jum", 0f),
            DailyUsage("Sab", 0f),
            DailyUsage("Min", 0f)
        )
    )
}
