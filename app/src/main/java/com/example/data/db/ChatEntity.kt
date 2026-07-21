package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val chatId: String,           // e.g. "chat_alex" or "group_cyber"
    val title: String,                        // Contact name or Group Title
    val isGroup: Boolean,
    val groupAdminId: String? = null,         // Admin user ID if it's a group
    val groupIconUrl: String? = null,         // Group icon url or preset string
    val peerUserId: String? = null,           // If direct 1-on-1, peer's userId
    val lastMessageText: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val encryptionKeyFingerprint: String = "AES-256-GCM"
)
