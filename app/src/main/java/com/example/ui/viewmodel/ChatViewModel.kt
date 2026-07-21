package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.CipherDatabase
import com.example.data.db.ChatEntity
import com.example.data.db.LinkedDeviceEntity
import com.example.data.db.MessageEntity
import com.example.data.db.MessageType
import com.example.data.db.UserEntity
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class CallType { VOICE, VIDEO }

data class ActiveCallState(
    val peerName: String,
    val peerAvatarPreset: Int,
    val callType: CallType,
    val isMuted: Boolean = false,
    val isVideoOn: Boolean = true,
    val isSpeakerOn: Boolean = true,
    val isScreenSharing: Boolean = false,
    val callDurationSeconds: Int = 0,
    val isConnected: Boolean = true,
    val encryptionBadge: String = "🔐 4K E2EE Encrypted Stream (AES-256-GCM)"
)

data class InAppNotification(
    val title: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis()
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val db = CipherDatabase.getInstance(application)
    val repository = ChatRepository(
        userDao = db.userDao(),
        chatDao = db.chatDao(),
        messageDao = db.messageDao(),
        linkedDeviceDao = db.linkedDeviceDao()
    )

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _chats = MutableStateFlow<List<ChatEntity>>(emptyList())
    val chats: StateFlow<List<ChatEntity>> = _chats.asStateFlow()

    private val _contacts = MutableStateFlow<List<UserEntity>>(emptyList())
    val contacts: StateFlow<List<UserEntity>> = _contacts.asStateFlow()

    private val _linkedDevices = MutableStateFlow<List<LinkedDeviceEntity>>(emptyList())
    val linkedDevices: StateFlow<List<LinkedDeviceEntity>> = _linkedDevices.asStateFlow()

    private val _selectedChatId = MutableStateFlow<String?>(null)
    val selectedChatId: StateFlow<String?> = _selectedChatId.asStateFlow()

    private val _activeChatMessages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val activeChatMessages: StateFlow<List<MessageEntity>> = _activeChatMessages.asStateFlow()

    private val _activeChat = MutableStateFlow<ChatEntity?>(null)
    val activeChat: StateFlow<ChatEntity?> = _activeChat.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0=Chats, 1=Calls, 2=Contacts, 3=Profile
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<UserEntity>>(emptyList())
    val searchResults: StateFlow<List<UserEntity>> = _searchResults.asStateFlow()

    private val _activeCallState = MutableStateFlow<ActiveCallState?>(null)
    val activeCallState: StateFlow<ActiveCallState?> = _activeCallState.asStateFlow()

    private val _inAppNotification = MutableStateFlow<InAppNotification?>(null)
    val inAppNotification: StateFlow<InAppNotification?> = _inAppNotification.asStateFlow()

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    // Dialog & UI Visibility Flags
    val isGroupCreationOpen = MutableStateFlow(false)
    val isAddContactOrGroupOpen = MutableStateFlow(false)
    val addModalInitialTab = MutableStateFlow(0) // 0 = Direct Chat/Contact, 1 = Group Chat
    val isProfileEditOpen = MutableStateFlow(false)
    val isSecurityVerificationOpen = MutableStateFlow(false)
    val isWebSyncManagerOpen = MutableStateFlow(false)
    val isGroupSettingsOpen = MutableStateFlow(false)
    val isAttachmentSheetOpen = MutableStateFlow(false)

    val groupMembers = MutableStateFlow<List<UserEntity>>(emptyList())

    val uiErrorMessage = MutableStateFlow<String?>(null)
    val uiSuccessMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()

            launch {
                repository.currentUser.collectLatest { user ->
                    _currentUser.value = user
                }
            }

            launch {
                repository.allChats.collectLatest { chatList ->
                    _chats.value = chatList
                    // Update active chat if open
                    _selectedChatId.value?.let { openId ->
                        _activeChat.value = chatList.find { it.chatId == openId }
                    }
                }
            }

            launch {
                repository.contacts.collectLatest { contactList ->
                    _contacts.value = contactList
                }
            }

            launch {
                repository.linkedDevices.collectLatest { devList ->
                    _linkedDevices.value = devList
                }
            }
        }
    }

    fun setSelectedTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank()) {
            viewModelScope.launch {
                _searchResults.value = repository.searchUsers(query)
            }
        } else {
            _searchResults.value = emptyList()
        }
    }

    fun openChat(chatId: String) {
        _selectedChatId.value = chatId
        viewModelScope.launch {
            repository.markChatAsRead(chatId)
            _activeChat.value = repository.getChatById(chatId)
            repository.getMessagesForChat(chatId).collectLatest { msgs ->
                _activeChatMessages.value = msgs
            }
        }
    }

    fun closeChat() {
        _selectedChatId.value = null
        _activeChat.value = null
        _activeChatMessages.value = emptyList()
    }

    fun sendMessage(
        text: String,
        type: MessageType = MessageType.TEXT,
        mediaUrl: String? = null,
        fileName: String? = null,
        fileSize: String? = null
    ) {
        val chatId = _selectedChatId.value ?: return
        if (text.isBlank() && type == MessageType.TEXT) return

        viewModelScope.launch {
            repository.sendMessage(
                chatId = chatId,
                text = text,
                type = type,
                mediaUrl = mediaUrl,
                fileName = fileName,
                fileSize = fileSize
            )
        }
    }

    fun toggleOfflineMode() {
        val current = _isOfflineMode.value
        _isOfflineMode.value = !current
        if (!current) {
            triggerNotification("Offline Caching Mode Active", "Messages will be encrypted and saved to local Room DB.")
        } else {
            triggerNotification("Network Synchronized", "Online E2EE connection re-established with peer nodes.")
        }
    }

    fun startCall(peerName: String, peerAvatarPreset: Int, callType: CallType) {
        _activeCallState.value = ActiveCallState(
            peerName = peerName,
            peerAvatarPreset = peerAvatarPreset,
            callType = callType
        )
        // Increment call duration timer in background
        viewModelScope.launch {
            while (_activeCallState.value != null) {
                kotlinx.coroutines.delay(1000)
                _activeCallState.value?.let { current ->
                    _activeCallState.value = current.copy(callDurationSeconds = current.callDurationSeconds + 1)
                }
            }
        }
    }

    fun toggleMute() {
        _activeCallState.value?.let { current ->
            _activeCallState.value = current.copy(isMuted = !current.isMuted)
        }
    }

    fun toggleVideo() {
        _activeCallState.value?.let { current ->
            _activeCallState.value = current.copy(isVideoOn = !current.isVideoOn)
        }
    }

    fun toggleSpeaker() {
        _activeCallState.value?.let { current ->
            _activeCallState.value = current.copy(isSpeakerOn = !current.isSpeakerOn)
        }
    }

    fun toggleScreenSharing() {
        _activeCallState.value?.let { current ->
            val nowSharing = !current.isScreenSharing
            _activeCallState.value = current.copy(isScreenSharing = nowSharing)
            if (nowSharing) {
                triggerNotification("Screen Sharing Active", "Encrypted screen frame stream active.")
            }
        }
    }

    fun endCall() {
        _activeCallState.value?.let { state ->
            val callDuration = String.format("%02d:%02d", state.callDurationSeconds / 60, state.callDurationSeconds % 60)
            _selectedChatId.value?.let { chatId ->
                viewModelScope.launch {
                    repository.sendMessage(
                        chatId = chatId,
                        text = "Encrypted ${state.callType.name.lowercase().replaceFirstChar { it.uppercase() }} Call ended ($callDuration)",
                        type = MessageType.CALL_LOG
                    )
                }
            }
        }
        _activeCallState.value = null
    }

    fun openAddContactOrGroupModal(initialTab: Int = 0) {
        addModalInitialTab.value = initialTab
        isAddContactOrGroupOpen.value = true
    }

    fun closeAddContactOrGroupModal() {
        isAddContactOrGroupOpen.value = false
    }

    fun addContactByIdOrUsernameAndStartChat(input: String) {
        if (input.isBlank()) {
            uiErrorMessage.value = "Please enter a User ID or @username"
            return
        }
        viewModelScope.launch {
            val res = repository.addContactByIdOrUsername(input)
            res.onSuccess { user ->
                isAddContactOrGroupOpen.value = false
                initiateDirectChatWithUser(user)
                triggerNotification("Contact Added", "Encrypted session started with ${user.displayName} (${user.username})")
            }.onFailure { err ->
                uiErrorMessage.value = err.message ?: "Could not find or add user"
            }
        }
    }

    suspend fun findUserByIdOrUsername(input: String): UserEntity? {
        return repository.findUserByIdOrUsername(input)
    }

    fun initiateDirectChatWithUser(targetUser: UserEntity) {
        viewModelScope.launch {
            val newChat = repository.createDirectChatWithUser(targetUser)
            openChat(newChat.chatId)
        }
    }

    fun createGroupChat(title: String, selectedUserIds: List<String>) {
        if (title.isBlank()) {
            uiErrorMessage.value = "Please enter a group title"
            return
        }
        viewModelScope.launch {
            val res = repository.createGroupChat(title.trim(), selectedUserIds)
            res.onSuccess { group ->
                isGroupCreationOpen.value = false
                openChat(group.chatId)
                triggerNotification("Group Created", "'${group.title}' E2EE group is active. You are Admin.")
            }.onFailure { err ->
                uiErrorMessage.value = err.message ?: "Failed to create group"
            }
        }
    }

    fun loadGroupMembers(groupId: String) {
        viewModelScope.launch {
            groupMembers.value = repository.getGroupMemberUsers(groupId)
        }
    }

    fun updateGroupDetails(groupId: String, newTitle: String, newIcon: String?) {
        viewModelScope.launch {
            val res = repository.updateGroupDetails(groupId, newTitle, newIcon)
            res.onSuccess {
                uiSuccessMessage.value = "Group settings updated successfully!"
                loadGroupMembers(groupId)
            }.onFailure { err ->
                uiErrorMessage.value = err.message
            }
        }
    }

    fun addGroupMember(groupId: String, userId: String) {
        viewModelScope.launch {
            val res = repository.addGroupMember(groupId, userId)
            res.onSuccess {
                uiSuccessMessage.value = "Member added to group by Admin"
                loadGroupMembers(groupId)
            }.onFailure { err ->
                uiErrorMessage.value = err.message
            }
        }
    }

    fun removeGroupMember(groupId: String, userId: String) {
        viewModelScope.launch {
            val res = repository.removeGroupMember(groupId, userId)
            res.onSuccess {
                uiSuccessMessage.value = "Member removed from group by Admin"
                loadGroupMembers(groupId)
            }.onFailure { err ->
                uiErrorMessage.value = err.message
            }
        }
    }

    fun updateProfile(displayName: String, username: String, status: String, avatarPreset: Int) {
        viewModelScope.launch {
            val res = repository.updateUserProfile(displayName, username, status, avatarPreset)
            res.onSuccess {
                isProfileEditOpen.value = false
                uiSuccessMessage.value = "Profile updated! Username '$username' verified unique."
            }.onFailure { err ->
                uiErrorMessage.value = err.message
            }
        }
    }

    fun linkNewWebBrowserDevice() {
        viewModelScope.launch {
            val dev = repository.linkNewWebBrowserDevice()
            uiSuccessMessage.value = "Linked new Web Browser device (${dev.browserName}) via E2EE QR Sync!"
        }
    }

    fun revokeWebDevice(deviceId: String) {
        viewModelScope.launch {
            repository.revokeWebDevice(deviceId)
            uiSuccessMessage.value = "Web Browser session revoked successfully."
        }
    }

    fun triggerNotification(title: String, body: String) {
        _inAppNotification.value = InAppNotification(title, body)
        viewModelScope.launch {
            kotlinx.coroutines.delay(4000)
            if (_inAppNotification.value?.title == title) {
                _inAppNotification.value = null
            }
        }
    }

    fun clearToastMessages() {
        uiErrorMessage.value = null
        uiSuccessMessage.value = null
    }
}
