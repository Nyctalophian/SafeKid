package com.example.safekid.data

import com.example.safekid.data.filter.DomainFilterEngine
import com.example.safekid.data.filter.DomainStatus
import com.example.safekid.data.model.ActivityStatus
import com.example.safekid.data.model.NotificationType
import com.example.safekid.data.repository.FakeSafeKidRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainRiskFlowTest {
    @Test
    fun evaluationRulesAndRecordedAlertsStayInSync() = runBlocking {
        assertEquals(DomainStatus.ALLOWED, DomainFilterEngine.evaluate("www.google.com/path").status)
        assertEquals(DomainStatus.BLOCKED, DomainFilterEngine.evaluate("phishing-test.com").status)
        assertEquals(DomainStatus.REVIEW, DomainFilterEngine.evaluate("unlisted-domain.example").status)
        assertEquals(
            DomainStatus.BLOCKED,
            DomainFilterEngine.evaluate("google.com", customBlockedDomains = setOf("google.com")).status
        )

        val repository = FakeSafeKidRepositoryImpl.getInstance()
        val blockedResult = repository.evaluateAndRecordDomain("phishing-test.com")
        val blockedActivity = repository.getActivities().first().first()
        val blockedNotification = repository.getNotifications().first().first()
        assertEquals(DomainStatus.BLOCKED, blockedResult.status)
        assertEquals(ActivityStatus.DIBLOKIR, blockedActivity.status)
        assertEquals(blockedActivity.id, blockedNotification.relatedActivityId)
        assertEquals(NotificationType.PERINGATAN, blockedNotification.type)
        assertTrue(blockedActivity.timestamp.startsWith("Demo •"))
        assertTrue(blockedActivity.details.contains("bukan aktivitas jaringan"))

        val reviewResult = repository.evaluateAndRecordDomain("unlisted-domain.example")
        val reviewActivity = repository.getActivities().first().first()
        val reviewNotification = repository.getNotifications().first().first()
        assertEquals(DomainStatus.REVIEW, reviewResult.status)
        assertEquals(ActivityStatus.PERLU_DITINJAU, reviewActivity.status)
        assertEquals(reviewActivity.id, reviewNotification.relatedActivityId)

        val allowedResult = repository.evaluateAndRecordDomain("google.com")
        val allowedActivity = repository.getActivities().first().first()
        assertEquals(DomainStatus.ALLOWED, allowedResult.status)
        assertEquals(ActivityStatus.DIZINKAN, allowedActivity.status)
        assertFalse(repository.getNotifications().first().any { it.relatedActivityId == allowedActivity.id })
    }
}
