package com.example.safekid.data.source

import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.data.model.ChildDevice
import com.example.safekid.data.model.DailyUsage
import com.example.safekid.data.model.ReportSummary
import java.util.Calendar

fun getCurrentWeekPeriod(calendar: Calendar = Calendar.getInstance()): String {
    val cal = calendar.clone() as Calendar
    cal.firstDayOfWeek = Calendar.SUNDAY
    cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)

    val startDay = cal.get(Calendar.DAY_OF_MONTH)
    val startMonth = cal.get(Calendar.MONTH)
    val startYear = cal.get(Calendar.YEAR)

    cal.add(Calendar.DAY_OF_MONTH, 6)

    val endDay = cal.get(Calendar.DAY_OF_MONTH)
    val endMonth = cal.get(Calendar.MONTH)
    val endYear = cal.get(Calendar.YEAR)

    val monthNames = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    val startMonthStr = monthNames[startMonth]
    val endMonthStr = monthNames[endMonth]

    return when {
        startYear != endYear -> "$startDay $startMonthStr $startYear – $endDay $endMonthStr $endYear"
        startMonth != endMonth -> "$startDay $startMonthStr – $endDay $endMonthStr $endYear"
        else -> "$startDay – $endDay $endMonthStr $endYear"
    }
}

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

    val activityItems: List<ActivityItem> = emptyList()

    val blockedDomains: List<BlockedDomainItem> = emptyList()

    val reportSummary = ReportSummary(
        period = getCurrentWeekPeriod(),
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
