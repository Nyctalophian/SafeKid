package com.example.safekid.ui.activity

import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityFilterTest {
    private val activities = listOf(
        item("allowed", "google.com", "Aturan izin", ActivityStatus.DIZINKAN),
        item("review", "unknown.example", "Belum terdaftar", ActivityStatus.PERLU_DITINJAU),
        item("blocked", "phishing-test.com", "Aturan blokir", ActivityStatus.DIBLOKIR)
    )

    @Test
    fun allThreeFiltersAndDomainSearchReturnMatchingItems() {
        assertEquals(listOf("allowed", "review", "blocked"), filterActivities(activities, "", 0).map { it.id })
        assertEquals(listOf("review"), filterActivities(activities, "", 1).map { it.id })
        assertEquals(listOf("blocked"), filterActivities(activities, "", 2).map { it.id })
        assertEquals(listOf("blocked"), filterActivities(activities, "PHISHING", 0).map { it.id })
        assertEquals(listOf("review"), filterActivities(activities, "Belum", 1).map { it.id })
    }

    private fun item(id: String, domain: String, category: String, status: ActivityStatus) =
        ActivityItem(
            id = id,
            domainName = domain,
            timestamp = "Demo",
            duration = "Pemeriksaan wali",
            category = category,
            status = status
        )
}
