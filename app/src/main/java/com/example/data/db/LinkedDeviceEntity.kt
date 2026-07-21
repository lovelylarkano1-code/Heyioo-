package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "linked_devices")
data class LinkedDeviceEntity(
    @PrimaryKey val deviceId: String,          // e.g. "DEV-WEB-991"
    val browserName: String,                    // e.g. "Chrome on macOS"
    val location: String,                       // e.g. "San Francisco, US"
    val ipAddress: String,                      // e.g. "192.168.1.104"
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    val isCurrentDevice: Boolean = false
)
