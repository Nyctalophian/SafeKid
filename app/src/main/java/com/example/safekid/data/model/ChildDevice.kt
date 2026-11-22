package com.example.safekid.data.model

data class ChildDevice(
    val id: String,
    val childName: String,
    val deviceName: String,
    val isActive: Boolean,
    val lastSyncMinutesAgo: Int,
    val age: Int
)
