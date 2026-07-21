package com.example.data.repository

import com.example.data.crypto.E2EEManager
import com.example.data.db.ChatDao
import com.example.data.db.ChatEntity
import com.example.data.db.DeliveryStatus
import com.example.data.db.GroupMemberEntity
import com.example.data.db.LinkedDeviceDao
import com.example.data.db.LinkedDeviceEntity
import com.example.data.db.MessageDao
import com.example.data.db.MessageEntity
import com.example.data.db.MessageType
import com.example.data.db.UserDao
import com.example.data.db.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.UUID

class ChatRepository(
    private val userDao: UserDao,
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val linkedDeviceDao: LinkedDeviceDao
) {
    val currentUser: Flow<UserEntity?> = userDao.getCurrentUserFlow()
    val allChats: Flow<List<ChatEntity>> = chatDao.getAllChatsFlow()
    val contacts: Flow<List<UserEntity>> = userDao.getAllContactsFlow()
    val linkedDevices: Flow<List<LinkedDeviceEntity>> = linkedDeviceDao.getAllLinkedDevicesFlow()

    suspend fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForChatFlow(chatId)
    }

    suspend fun getChatById(chatId: String): ChatEntity? {
        return chatDao.getChatById(chatId)
    }

    suspend fun getUserById(userId: String): UserEntity? {
        return userDao.getUserById(userId)
    }

    suspend fun getUserByUsername(username: String): UserEntity? {
        var cleanHandle = username.trim()
        if (!cleanHandle.startsWith("@")) {
            cleanHandle = "@$cleanHandle"
        }
        return userDao.getUserByUsername(cleanHandle)
    }

    suspend fun searchUsers(query: String): List<UserEntity> {
        val clean = query.trim()
        return userDao.searchUsers(clean)
    }

    suspend fun findUserByIdOrUsername(input: String): UserEntity? {
        val clean = input.trim()
        if (clean.isBlank()) return null
        
        // 1. Check exact user ID match
        var user = userDao.getUserById(clean)
        if (user != null) return user

        // 2. Check exact username match
        user = getUserByUsername(clean)
        if (user != null) return user

        // 3. Search substring matches
        val matches = userDao.searchUsers(clean)
        return matches.firstOrNull()
    }

    suspend fun addContactByIdOrUsername(input: String): Result<UserEntity> {
        val clean = input.trim()
        if (clean.isBlank()) return Result.failure(Exception("Please enter a User ID, @username, or display name"))

        var user = findUserByIdOrUsername(clean)

        if (user == null) {
            // Register a new E2EE contact dynamically on the network directory
            val formattedUsername = if (clean.startsWith("@")) clean else "@${clean.lowercase().replace(" ", "_")}"
            val formattedId = if (clean.startsWith("USR-")) clean.uppercase() else "USR-${clean.uppercase().replace("@", "").take(6)}-${(10..99).random()}"
            val displayName = clean.replace("@", "").replace("USR-", "").replace("_", " ").trim()
                .split(" ").joinToString(" ") { it.lowercase().replaceFirstChar { char -> char.uppercase() } }

            val myPubKey = E2EEManager.getMyPublicKeyPem()
            user = UserEntity(
                userId = formattedId,
                username = formattedUsername,
                displayName = if (displayName.isBlank()) "Cipher Peer" else displayName,
                status = "🔐 Verified E2EE Identity Contact",
                avatarPreset = (1..5).random(),
                publicKeyPem = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQE...",
                safetyNumber = E2EEManager.generateSafetyNumber(myPubKey, "PUB_$formattedId"),
                isOnline = true,
                isCurrentUser = false
            )
            userDao.insertUser(user)
        }

        return Result.success(user)
    }

    suspend fun searchMessages(query: String): List<MessageEntity> {
        return messageDao.searchMessages(query)
    }

    suspend fun seedInitialDataIfNeeded() {
        val current = userDao.getCurrentUser()
        if (current == null) {
            val myPubKey = E2EEManager.getMyPublicKeyPem()
            val me = UserEntity(
                userId = "USR-ME-9021",
                username = "@cyber_pioneer",
                displayName = "Alex Cipher",
                status = "🔐 E2EE Active | Encrypted Session",
                avatarPreset = 0,
                publicKeyPem = myPubKey,
                safetyNumber = "88291-00291-44910-10293-88210-90128",
                isOnline = true,
                isCurrentUser = true
            )
            userDao.insertUser(me)

            // Seed Contacts
            val contactList = listOf(
                UserEntity(
                    userId = "USR-ELENA-01",
                    username = "@elena_sec",
                    displayName = "Elena Vance",
                    status = "🛡️ Cryptography Research Lead",
                    avatarPreset = 1,
                    publicKeyPem = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQE...",
                    safetyNumber = E2EEManager.generateSafetyNumber(myPubKey, "PUB_ELENA")
                ),
                UserEntity(
                    userId = "USR-MARCUS-02",
                    username = "@marcus_dev",
                    displayName = "Marcus Thorne",
                    status = "⚡ Building decentralized protocols",
                    avatarPreset = 2,
                    publicKeyPem = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQE...",
                    safetyNumber = E2EEManager.generateSafetyNumber(myPubKey, "PUB_MARCUS")
                ),
                UserEntity(
                    userId = "USR-SOPHIA-03",
                    username = "@sophia_ai",
                    displayName = "Sophia Zhang",
                    status = "💻 Open Source Security Enthusiast",
                    avatarPreset = 3,
                    publicKeyPem = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQE...",
                    safetyNumber = E2EEManager.generateSafetyNumber(myPubKey, "PUB_SOPHIA")
                ),
                UserEntity(
                    userId = "USR-KAI-04",
                    username = "@kai_network",
                    displayName = "Kai Nakamura",
                    status = "🌐 Node operator & E2EE specialist",
                    avatarPreset = 4,
                    publicKeyPem = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQE...",
                    safetyNumber = E2EEManager.generateSafetyNumber(myPubKey, "PUB_KAI")
                )
            )
            userDao.insertUsers(contactList)

            // Seed Chats
            val chatElena = ChatEntity(
                chatId = "chat_elena",
                title = "Elena Vance",
                isGroup = false,
                peerUserId = "USR-ELENA-01",
                lastMessageText = "The RSA key exchange verified successfully! 🔒",
                lastMessageTime = System.currentTimeMillis() - 3600000,
                unreadCount = 2,
                isPinned = true,
                encryptionKeyFingerprint = "AES-256-GCM + X25519"
            )

            val chatMarcus = ChatEntity(
                chatId = "chat_marcus",
                title = "Marcus Thorne",
                isGroup = false,
                peerUserId = "USR-MARCUS-02",
                lastMessageText = "Sent you the encrypted system architecture diagram.",
                lastMessageTime = System.currentTimeMillis() - 86400000,
                unreadCount = 0,
                isPinned = false,
                encryptionKeyFingerprint = "AES-256-GCM"
            )

            val chatGroupAdmin = ChatEntity(
                chatId = "group_cipher_core",
                title = "Cipher Core Team 🛡️",
                isGroup = true,
                groupAdminId = "USR-ME-9021", // ME IS ADMIN!
                groupIconUrl = "img_group_cyber_sec",
                lastMessageText = "Alex (Admin): E2EE protocol upgrade v2.4 deployed.",
                lastMessageTime = System.currentTimeMillis() - 1800000,
                unreadCount = 1,
                isPinned = true,
                encryptionKeyFingerprint = "AES-256-GCM Group Key"
            )

            chatDao.insertChats(listOf(chatElena, chatMarcus, chatGroupAdmin))

            // Seed Group Members for Core Team
            chatDao.insertGroupMembers(
                listOf(
                    GroupMemberEntity(groupId = "group_cipher_core", userId = "USR-ME-9021", isAdmin = true),
                    GroupMemberEntity(groupId = "group_cipher_core", userId = "USR-ELENA-01", isAdmin = false),
                    GroupMemberEntity(groupId = "group_cipher_core", userId = "USR-MARCUS-02", isAdmin = false),
                    GroupMemberEntity(groupId = "group_cipher_core", userId = "USR-SOPHIA-03", isAdmin = false)
                )
            )

            // Seed Messages for Elena Chat
            val elenaMessages = listOf(
                createEncryptedMessage(
                    chatId = "chat_elena",
                    senderId = "USR-ELENA-01",
                    senderName = "Elena Vance",
                    text = "Hey Alex! Is the new end-to-end encryption key active on your node?",
                    timestamp = System.currentTimeMillis() - 7200000
                ),
                createEncryptedMessage(
                    chatId = "chat_elena",
                    senderId = "USR-ME-9021",
                    senderName = "Alex Cipher",
                    text = "Yes Elena, AES-256-GCM with Double Ratchet is fully online! All cache is local.",
                    timestamp = System.currentTimeMillis() - 5400000
                ),
                createEncryptedMessage(
                    chatId = "chat_elena",
                    senderId = "USR-ELENA-01",
                    senderName = "Elena Vance",
                    text = "The RSA key exchange verified successfully! 🔒",
                    timestamp = System.currentTimeMillis() - 3600000
                )
            )

            // Seed Messages for Group
            val groupMessages = listOf(
                createEncryptedMessage(
                    chatId = "group_cipher_core",
                    senderId = "USR-SOPHIA-03",
                    senderName = "Sophia Zhang",
                    text = "Team, offline message cache synchronization is running smoothly.",
                    timestamp = System.currentTimeMillis() - 3600000
                ),
                createEncryptedMessage(
                    chatId = "group_cipher_core",
                    senderId = "USR-ME-9021",
                    senderName = "Alex Cipher",
                    text = "Alex (Admin): E2EE protocol upgrade v2.4 deployed.",
                    timestamp = System.currentTimeMillis() - 1800000
                )
            )

            messageDao.insertMessages(elenaMessages + groupMessages)

            // Seed Web Linked Devices
            val devices = listOf(
                LinkedDeviceEntity(
                    deviceId = "DEV-WEB-101",
                    browserName = "Chrome 126 / macOS Sonoma",
                    location = "San Francisco, USA",
                    ipAddress = "192.168.1.104",
                    lastActiveTimestamp = System.currentTimeMillis() - 120000,
                    isCurrentDevice = true
                ),
                LinkedDeviceEntity(
                    deviceId = "DEV-WEB-102",
                    browserName = "Firefox 127 / Windows 11",
                    location = "New York, USA",
                    ipAddress = "172.16.0.42",
                    lastActiveTimestamp = System.currentTimeMillis() - 86400000,
                    isCurrentDevice = false
                )
            )
            linkedDeviceDao.insertDevices(devices)
        }
    }

    private fun createEncryptedMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        text: String,
        timestamp: Long = System.currentTimeMillis(),
        type: MessageType = MessageType.TEXT,
        mediaUrl: String? = null,
        fileName: String? = null,
        fileSize: String? = null
    ): MessageEntity {
        val payload = E2EEManager.encryptMessage(text)
        return MessageEntity(
            messageId = "MSG-" + UUID.randomUUID().toString().take(8),
            chatId = chatId,
            senderId = senderId,
            senderName = senderName,
            encryptedBlob = payload.encryptedBlob,
            keyBase64 = payload.keyBase64,
            decryptedContent = text,
            timestamp = timestamp,
            type = type,
            mediaUrl = mediaUrl,
            fileName = fileName,
            fileSize = fileSize,
            isEncrypted = true,
            algorithm = payload.algorithm,
            deliveryStatus = DeliveryStatus.READ
        )
    }

    suspend fun sendMessage(
        chatId: String,
        text: String,
        type: MessageType = MessageType.TEXT,
        mediaUrl: String? = null,
        fileName: String? = null,
        fileSize: String? = null
    ) {
        val me = userDao.getCurrentUser() ?: return
        val encryptedPayload = E2EEManager.encryptMessage(text)

        val msg = MessageEntity(
            messageId = "MSG-" + UUID.randomUUID().toString().take(8),
            chatId = chatId,
            senderId = me.userId,
            senderName = me.displayName,
            encryptedBlob = encryptedPayload.encryptedBlob,
            keyBase64 = encryptedPayload.keyBase64,
            decryptedContent = text,
            timestamp = System.currentTimeMillis(),
            type = type,
            mediaUrl = mediaUrl,
            fileName = fileName,
            fileSize = fileSize,
            isEncrypted = true,
            algorithm = encryptedPayload.algorithm,
            deliveryStatus = DeliveryStatus.SENT
        )

        messageDao.insertMessage(msg)
        val previewText = when (type) {
            MessageType.IMAGE -> "📷 Encrypted Photo"
            MessageType.FILE -> "📄 $fileName"
            MessageType.AUDIO -> "🎵 Encrypted Voice Note"
            else -> text
        }
        chatDao.updateLastMessage(chatId, previewText, System.currentTimeMillis())

        // Simulate automated encrypted peer response after 2.5 seconds if direct chat
        val chat = chatDao.getChatById(chatId)
        if (chat != null && !chat.isGroup && chat.peerUserId != null) {
            CoroutineScope(Dispatchers.IO).launch {
                kotlinx.coroutines.delay(2500)
                simulatePeerReply(chat, text)
            }
        }
    }

    private suspend fun simulatePeerReply(chat: ChatEntity, myMessage: String) {
        val peer = userDao.getUserById(chat.peerUserId ?: "") ?: return
        val replyText = when {
            myMessage.contains("call", ignoreCase = true) -> "I'm free for an E2EE video call right now! 🎥"
            myMessage.contains("file", ignoreCase = true) || myMessage.contains("doc", ignoreCase = true) -> "Received and decrypted the attachment safely. 🔒"
            myMessage.contains("hello", ignoreCase = true) || myMessage.contains("hi", ignoreCase = true) -> "Hey Alex! Encrypted session verified."
            else -> "Secured & decrypted message received on node: '${myMessage.take(20)}...'"
        }

        val encryptedPayload = E2EEManager.encryptMessage(replyText)
        val peerMsg = MessageEntity(
            messageId = "MSG-" + UUID.randomUUID().toString().take(8),
            chatId = chat.chatId,
            senderId = peer.userId,
            senderName = peer.displayName,
            encryptedBlob = encryptedPayload.encryptedBlob,
            keyBase64 = encryptedPayload.keyBase64,
            decryptedContent = replyText,
            timestamp = System.currentTimeMillis(),
            type = MessageType.TEXT,
            isEncrypted = true,
            algorithm = encryptedPayload.algorithm,
            deliveryStatus = DeliveryStatus.READ
        )

        messageDao.insertMessage(peerMsg)
        chatDao.updateLastMessage(chat.chatId, replyText, System.currentTimeMillis())
    }

    suspend fun markChatAsRead(chatId: String) {
        chatDao.markChatAsRead(chatId)
    }

    suspend fun createDirectChatWithUser(peerUser: UserEntity): ChatEntity {
        val existing = chatDao.getDirectChatByPeerId(peerUser.userId)
        if (existing != null) return existing

        val chatId = "chat_" + peerUser.userId.replace("-", "_").lowercase()
        val newChat = ChatEntity(
            chatId = chatId,
            title = peerUser.displayName,
            isGroup = false,
            peerUserId = peerUser.userId,
            lastMessageText = "Encrypted conversation initiated 🔒",
            lastMessageTime = System.currentTimeMillis(),
            unreadCount = 0,
            isPinned = false,
            encryptionKeyFingerprint = "AES-256-GCM + X25519"
        )
        chatDao.insertChat(newChat)
        return newChat
    }

    suspend fun createGroupChat(
        groupTitle: String,
        memberUserIds: List<String>,
        groupIcon: String? = "img_group_cyber_sec"
    ): Result<ChatEntity> {
        val me = userDao.getCurrentUser() ?: return Result.failure(Exception("Not logged in"))
        val groupId = "group_" + UUID.randomUUID().toString().take(8)

        val newGroup = ChatEntity(
            chatId = groupId,
            title = groupTitle,
            isGroup = true,
            groupAdminId = me.userId, // CREATOR IS ADMIN
            groupIconUrl = groupIcon,
            lastMessageText = "Group created by Admin ${me.displayName} 🛡️",
            lastMessageTime = System.currentTimeMillis(),
            unreadCount = 0,
            isPinned = true,
            encryptionKeyFingerprint = "AES-256-GCM Group Key"
        )

        chatDao.insertChat(newGroup)

        // Add creator admin member
        val members = mutableListOf(
            GroupMemberEntity(groupId = groupId, userId = me.userId, isAdmin = true)
        )
        memberUserIds.distinct().filter { it != me.userId }.forEach { userId ->
            members.add(GroupMemberEntity(groupId = groupId, userId = userId, isAdmin = false))
        }
        chatDao.insertGroupMembers(members)

        // Insert initial system message
        val sysMsg = createEncryptedMessage(
            chatId = groupId,
            senderId = me.userId,
            senderName = me.displayName,
            text = "Group '${groupTitle}' created with End-to-End Encryption. Admin: ${me.displayName}",
            type = MessageType.SYSTEM
        )
        messageDao.insertMessage(sysMsg)

        return Result.success(newGroup)
    }

    suspend fun updateGroupDetails(
        groupId: String,
        newTitle: String,
        newGroupIcon: String?
    ): Result<Unit> {
        val chat = chatDao.getChatById(groupId) ?: return Result.failure(Exception("Group not found"))
        val me = userDao.getCurrentUser() ?: return Result.failure(Exception("User not found"))

        if (chat.groupAdminId != me.userId) {
            return Result.failure(Exception("Only the group administrator can update group settings"))
        }

        val updated = chat.copy(
            title = newTitle,
            groupIconUrl = newGroupIcon ?: chat.groupIconUrl
        )
        chatDao.updateChat(updated)

        val sysMsg = createEncryptedMessage(
            chatId = groupId,
            senderId = me.userId,
            senderName = me.displayName,
            text = "Group settings updated by Admin.",
            type = MessageType.SYSTEM
        )
        messageDao.insertMessage(sysMsg)

        return Result.success(Unit)
    }

    suspend fun addGroupMember(groupId: String, targetUserId: String): Result<Unit> {
        val chat = chatDao.getChatById(groupId) ?: return Result.failure(Exception("Group not found"))
        val me = userDao.getCurrentUser() ?: return Result.failure(Exception("User not found"))

        if (chat.groupAdminId != me.userId) {
            return Result.failure(Exception("Only the group administrator can add members"))
        }

        val targetUser = userDao.getUserById(targetUserId) ?: return Result.failure(Exception("User not found"))
        chatDao.insertGroupMember(GroupMemberEntity(groupId = groupId, userId = targetUserId, isAdmin = false))

        val sysMsg = createEncryptedMessage(
            chatId = groupId,
            senderId = me.userId,
            senderName = me.displayName,
            text = "${targetUser.displayName} was added to the group by Admin.",
            type = MessageType.SYSTEM
        )
        messageDao.insertMessage(sysMsg)

        return Result.success(Unit)
    }

    suspend fun removeGroupMember(groupId: String, targetUserId: String): Result<Unit> {
        val chat = chatDao.getChatById(groupId) ?: return Result.failure(Exception("Group not found"))
        val me = userDao.getCurrentUser() ?: return Result.failure(Exception("User not found"))

        if (chat.groupAdminId != me.userId) {
            return Result.failure(Exception("Only the group administrator can remove members"))
        }

        val targetUser = userDao.getUserById(targetUserId)
        chatDao.removeGroupMember(groupId, targetUserId)

        val sysMsg = createEncryptedMessage(
            chatId = groupId,
            senderId = me.userId,
            senderName = me.displayName,
            text = "${targetUser?.displayName ?: "Member"} was removed from group by Admin.",
            type = MessageType.SYSTEM
        )
        messageDao.insertMessage(sysMsg)

        return Result.success(Unit)
    }

    suspend fun getGroupMemberUsers(groupId: String): List<UserEntity> {
        val userIds = chatDao.getGroupMemberUserIds(groupId)
        val list = mutableListOf<UserEntity>()
        userIds.forEach { id ->
            userDao.getUserById(id)?.let { list.add(it) }
        }
        return list
    }

    suspend fun updateUserProfile(
        newDisplayName: String,
        newUsername: String,
        newStatus: String,
        newAvatarPreset: Int
    ): Result<Unit> {
        val current = userDao.getCurrentUser() ?: return Result.failure(Exception("User not found"))

        var formattedUsername = newUsername.trim()
        if (!formattedUsername.startsWith("@")) {
            formattedUsername = "@$formattedUsername"
        }

        if (formattedUsername.length < 3) {
            return Result.failure(Exception("Username must be at least 3 characters long"))
        }

        // Check handle uniqueness
        val isTaken = userDao.isUsernameTakenByOthers(formattedUsername, current.userId)
        if (isTaken > 0) {
            return Result.failure(Exception("The handle '$formattedUsername' is already taken across the platform. Please choose a unique username."))
        }

        val updatedUser = current.copy(
            displayName = newDisplayName.trim(),
            username = formattedUsername,
            status = newStatus.trim(),
            avatarPreset = newAvatarPreset
        )

        userDao.updateUser(updatedUser)
        return Result.success(Unit)
    }

    suspend fun revokeWebDevice(deviceId: String) {
        linkedDeviceDao.revokeDevice(deviceId)
    }

    suspend fun linkNewWebBrowserDevice(): LinkedDeviceEntity {
        val newDev = LinkedDeviceEntity(
            deviceId = "DEV-WEB-" + UUID.randomUUID().toString().take(6).uppercase(),
            browserName = "Safari 17 / macOS Sonoma (Linked Web)",
            location = "San Jose, USA",
            ipAddress = "192.168.1." + (100..200).random(),
            lastActiveTimestamp = System.currentTimeMillis(),
            isCurrentDevice = false
        )
        linkedDeviceDao.insertDevice(newDev)
        return newDev
    }
}
