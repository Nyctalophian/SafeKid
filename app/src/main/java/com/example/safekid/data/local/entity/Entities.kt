package com.example.safekid.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.safekid.data.model.ActivityStatus
import com.example.safekid.data.model.NotificationSeverity
import com.example.safekid.data.model.NotificationType

/**
 * Entity Room. Nama kolom = nama properti (dipakai juga oleh seeding di SafeKidDatabase).
 *
 * Kolom `createdAt` (epoch millis) dipakai untuk mengurutkan data terbaru lebih dulu,
 * karena model domain menyimpan waktu sebagai teks tampilan ("Simulasi • 10:30 • ...").
 */
@Entity(tableName = "child_devices")
data class ChildDeviceEntity(
    @PrimaryKey val id: String,
    val childName: String,
    val deviceName: String,
    val isActive: Boolean,
    val lastSyncMinutesAgo: Int,
    val age: Int
)

@Entity(tableName = "activities", indices = [Index("createdAt")])
data class ActivityEntity(
    @PrimaryKey val id: String,
    val domainName: String,
    val timestamp: String,
    val duration: String,
    val category: String,
    val status: ActivityStatus,
    val isFavorite: Boolean,
    val details: String,
    val createdAt: Long
)

@Entity(tableName = "blocked_domains", indices = [Index("createdAt")])
data class BlockedDomainEntity(
    @PrimaryKey val id: String,
    val domainName: String,
    val badgeType: String,
    val addedTime: String,
    val categoryReason: String,
    val securityNote: String,
    val isBlocked: Boolean,
    val createdAt: Long
)

@Entity(tableName = "notifications", indices = [Index("createdAt")])
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val domainName: String?,
    val timestamp: String,
    val message: String,
    val type: NotificationType,
    val severity: NotificationSeverity,
    val statusLabel: String,
    val actionLabel: String?,
    val isRead: Boolean,
    val relatedActivityId: String?,
    val createdAt: Long
)
