package com.example.safekid.data.repository

import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.data.model.ChildDevice
import com.example.safekid.data.model.NotificationItem
import com.example.safekid.data.model.ReportSummary
import kotlinx.coroutines.flow.Flow

interface SafeKidRepository {
    fun getChildDevices(): Flow<List<ChildDevice>>
    fun getActivities(): Flow<List<ActivityItem>>
    fun getBlockedDomains(): Flow<List<BlockedDomainItem>>
    fun getReportSummary(): Flow<ReportSummary>
    fun getNotifications(): Flow<List<NotificationItem>>

    suspend fun toggleFavorite(activityId: String)
    suspend fun addBlockedDomain(domainName: String, categoryReason: String = "Aturan Orang Tua")
    suspend fun unblockDomain(domainId: String)
    suspend fun getActivityById(id: String): ActivityItem?
    suspend fun searchActivities(query: String): List<ActivityItem>
    suspend fun searchBlockedDomains(query: String): List<BlockedDomainItem>

    suspend fun markNotificationAsRead(notificationId: String)
    suspend fun markAllNotificationsAsRead()
    suspend fun simulateRiskyActivity(isBlocked: Boolean)
}