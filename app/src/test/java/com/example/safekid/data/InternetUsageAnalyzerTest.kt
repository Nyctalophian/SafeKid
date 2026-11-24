package com.example.safekid.data

import com.example.safekid.data.analysis.InternetUsageAnalyzer
import com.example.safekid.data.analysis.SafetyLevel
import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InternetUsageAnalyzerTest {

    @Test
    fun analyze_emptyActivities_returnsEmptyAnalysis() {
        val result = InternetUsageAnalyzer.analyze(emptyList())

        assertEquals(0, result.totalMinutes)
        assertEquals("0j 0m", result.formattedTotalTime)
        assertEquals(SafetyLevel.SAFE, result.safetyLevel)
        assertEquals(100, result.safetyScore)
        assertTrue(result.categoryShares.isEmpty())
    }

    @Test
    fun analyze_safeActivities_returnsHighSafetyScore() {
        val sampleActivities = listOf(
            ActivityItem(
                id = "1",
                domainName = "brainly.co.id",
                timestamp = "10:00",
                duration = "30 mnt",
                category = "Edukasi",
                status = ActivityStatus.DIZINKAN
            ),
            ActivityItem(
                id = "2",
                domainName = "wikipedia.org",
                timestamp = "10:35",
                duration = "20 mnt",
                category = "Edukasi",
                status = ActivityStatus.DIZINKAN
            )
        )

        val result = InternetUsageAnalyzer.analyze(sampleActivities)

        assertEquals(50, result.totalMinutes)
        assertEquals(100, result.safetyScore)
        assertEquals(SafetyLevel.SAFE, result.safetyLevel)
        assertEquals("Edukasi & Belajar", result.topCategory)
        assertNotNull(result.summaryText)
        assertTrue(result.recommendations.isNotEmpty())
    }

    @Test
    fun analyze_riskyActivities_reducesSafetyScore() {
        val sampleActivities = listOf(
            ActivityItem(
                id = "1",
                domainName = "phishing-site.xyz",
                timestamp = "11:00",
                duration = "5 mnt",
                category = "Sumber tidak dikenal",
                status = ActivityStatus.PERLU_DITINJAU
            )
        )

        val result = InternetUsageAnalyzer.analyze(sampleActivities)

        assertTrue(result.safetyScore < 100)
        assertTrue(result.recommendations.any { it.isWarning })
    }
}
