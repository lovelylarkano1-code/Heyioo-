package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val userId: String,          // e.g. "USR-1029-A"
    val username: String,                    // e.g. "@alex_cipher" (MUST BE UNIQUE)
    val displayName: String,                 // e.g. "Alex Rivers"
    val status: String,                      // e.g. "🔐 E2EE Active | Encrypted"
    val avatarPreset: Int,                   // ID corresponding to avatar background/color
    val publicKeyPem: String,                // RSA Public Key
    val safetyNumber: String,                // 30-digit security verification fingerprint
    val isOnline: Boolean = true,
    val lastSeen: Long = System.currentTimeMillis(),
    val isCurrentUser: Boolean = false
)
