package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MessageType {
    TEXT,
    IMAGE,
    FILE,
    AUDIO,
    CALL_LOG,
    SYSTEM
}

enum class DeliveryStatus {
    QUEUED_OFFLINE,
    SENT,
    DELIVERED,
    READ
}

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val encryptedBlob: String,             // Encrypted cipher text stored safely in cache
    val keyBase64: String,                  // Secret key container
    val decryptedContent: String,          // Decrypted text for local view
    val timestamp: Long = System.currentTimeMillis(),
    val type: MessageType = MessageType.TEXT,
    val mediaUrl: String? = null,
    val fileName: String? = null,
    val fileSize: String? = null,
    val isEncrypted: Boolean = true,
    val algorithm: String = "AES-256-GCM",
    val deliveryStatus: DeliveryStatus = DeliveryStatus.READ
)
