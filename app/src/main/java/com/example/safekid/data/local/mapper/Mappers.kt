package com.example.safekid.data.local.mapper

import com.example.safekid.data.local.entity.ActivityEntity
import com.example.safekid.data.local.entity.BlockedDomainEntity
import com.example.safekid.data.local.entity.ChildDeviceEntity
import com.example.safekid.data.local.entity.NotificationEntity
import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.data.model.ChildDevice
import com.example.safekid.data.model.NotificationItem

fun ChildDeviceEntity.toModel() = ChildDevice(
    id = id,
    childName = childName,
    deviceName = deviceName,
    isActive = isActive,
    lastSyncMinutesAgo = lastSyncMinutesAgo,
    age = age
)

fun ChildDevice.toEntity() = ChildDeviceEntity(
    id = id,
    childName = childName,
    deviceName = deviceName,
    isActive = isActive,
    lastSyncMinutesAgo = lastSyncMinutesAgo,
    age = age
)

fun ActivityEntity.toModel() = ActivityItem(
    id = id,
    domainName = domainName,
    timestamp = timestamp,
    duration = duration,
    category = category,
    status = status,
    isFavorite = isFavorite,
    details = details
)

fun ActivityItem.toEntity(createdAt: Long) = ActivityEntity(
    id = id,
    domainName = domainName,
    timestamp = timestamp,
    duration = duration,
    category = category,
    status = status,
    isFavorite = isFavorite,
    details = details,
    createdAt = createdAt
)

fun BlockedDomainEntity.toModel() = BlockedDomainItem(
    id = id,
    domainName = domainName,
    badgeType = badgeType,
    addedTime = addedTime,
    categoryReason = categoryReason,
    securityNote = securityNote,
    isBlocked = isBlocked
)

fun BlockedDomainItem.toEntity(createdAt: Long) = BlockedDomainEntity(
    id = id,
    domainName = domainName,
    badgeType = badgeType,
    addedTime = addedTime,
    categoryReason = categoryReason,
    securityNote = securityNote,
    isBlocked = isBlocked,
    createdAt = createdAt
)

fun NotificationEntity.toModel() = NotificationItem(
    id = id,
    title = title,
    domainName = domainName,
    timestamp = timestamp,
    message = message,
    type = type,
    severity = severity,
    statusLabel = statusLabel,
    actionLabel = actionLabel,
    isRead = isRead,
    relatedActivityId = relatedActivityId
)

fun NotificationItem.toEntity(createdAt: Long) = NotificationEntity(
    id = id,
    title = title,
    domainName = domainName,
    timestamp = timestamp,
    message = message,
    type = type,
    severity = severity,
    statusLabel = statusLabel,
    actionLabel = actionLabel,
    isRead = isRead,
    relatedActivityId = relatedActivityId,
    createdAt = createdAt
)
