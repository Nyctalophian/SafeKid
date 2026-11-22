package com.example.safekid.data.model

data class BlockedDomainItem(
    val id: String,
    val domainName: String,
    val badgeType: String, // "Baru", "AI Auto", "Manual"
    val addedTime: String,
    val categoryReason: String,
    val securityNote: String = "",
    val isBlocked: Boolean = true
)
