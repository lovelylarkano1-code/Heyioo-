package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AvatarView
import com.example.ui.components.NotificationBanner
import com.example.ui.dialogs.AddContactOrGroupModal
import com.example.ui.dialogs.CreateGroupDialog
import com.example.ui.dialogs.GroupSettingsDialog
import com.example.ui.dialogs.SecurityVerificationDialog
import com.example.ui.dialogs.WebSyncManagerDialog
import com.example.ui.screens.ActiveChatScreen
import com.example.ui.screens.CallScreenOverlay
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.ChatListScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NavyDarkBackground
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextGraySecondary
import com.example.ui.theme.TextWhitePrimary
import com.example.ui.viewmodel.ChatViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                CipherChatMainApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CipherChatMainApp(viewModel: ChatViewModel) {
    val context = LocalContext.current

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val linkedDevices by viewModel.linkedDevices.collectAsStateWithLifecycle()

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedChatId by viewModel.selectedChatId.collectAsStateWithLifecycle()
    val activeChat by viewModel.activeChat.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    val activeCallState by viewModel.activeCallState.collectAsStateWithLifecycle()
    val inAppNotification by viewModel.inAppNotification.collectAsStateWithLifecycle()
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()

    val isGroupCreationOpen by viewModel.isGroupCreationOpen.collectAsStateWithLifecycle()
    val isAddContactOrGroupOpen by viewModel.isAddContactOrGroupOpen.collectAsStateWithLifecycle()
    val addModalInitialTab by viewModel.addModalInitialTab.collectAsStateWithLifecycle()
    val isSecurityVerificationOpen by viewModel.isSecurityVerificationOpen.collectAsStateWithLifecycle()
    val isWebSyncManagerOpen by viewModel.isWebSyncManagerOpen.collectAsStateWithLifecycle()
    val isGroupSettingsOpen by viewModel.isGroupSettingsOpen.collectAsStateWithLifecycle()
    val groupMembers by viewModel.groupMembers.collectAsStateWithLifecycle()

    val uiErrorMessage by viewModel.uiErrorMessage.collectAsStateWithLifecycle()
    val uiSuccessMessage by viewModel.uiSuccessMessage.collectAsStateWithLifecycle()

    // Handle Toast alerts
    LaunchedEffect(uiErrorMessage, uiSuccessMessage) {
        uiErrorMessage?.let {
            Toast.makeText(context, "⚠️ $it", Toast.LENGTH_LONG).show()
            viewModel.clearToastMessages()
        }
        uiSuccessMessage?.let {
            Toast.makeText(context, "✅ $it", Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessages()
        }
    }

    val totalUnread = chats.sumOf { it.unreadCount }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                if (selectedChatId == null && activeCallState == null) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = NavySurface),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarView(
                                    name = currentUser?.displayName ?: "Cipher",
                                    size = 36.dp,
                                    presetIndex = currentUser?.avatarPreset ?: 0
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Heyioo",
                                            color = TextWhitePrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = "E2EE Secured",
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isOfflineMode) "🔴 Offline • Cached local DB" else "🟢 E2EE Active • Cross-Device Sync",
                                        color = if (isOfflineMode) Color(0xFFEF4444) else EmeraldPrimary,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { viewModel.openAddContactOrGroupModal(0) }) {
                                Icon(
                                    imageVector = Icons.Default.PersonAdd,
                                    contentDescription = "Add Contact or Group",
                                    tint = EmeraldPrimary
                                )
                            }
                            IconButton(onClick = { viewModel.isWebSyncManagerOpen.value = true }) {
                                Icon(
                                    imageVector = Icons.Default.Computer,
                                    contentDescription = "Web Browser Sync",
                                    tint = CyanSecondary
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (selectedChatId == null && activeCallState == null) {
                    NavigationBar(
                        containerColor = NavySurface,
                        contentColor = TextWhitePrimary
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { viewModel.setSelectedTab(0) },
                            icon = {
                                if (totalUnread > 0) {
                                    BadgedBox(
                                        badge = { Badge { Text(totalUnread.toString()) } }
                                    ) {
                                        Icon(Icons.Default.Chat, contentDescription = "Chats")
                                    }
                                } else {
                                    Icon(Icons.Default.Chat, contentDescription = "Chats")
                                }
                            },
                            label = { Text("Chats") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldOnPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldPrimary,
                                unselectedIconColor = TextGraySecondary,
                                unselectedTextColor = TextGraySecondary
                            )
                        )

                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { viewModel.setSelectedTab(1) },
                            icon = { Icon(Icons.Default.Call, contentDescription = "Calls") },
                            label = { Text("Calls") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldOnPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldPrimary,
                                unselectedIconColor = TextGraySecondary,
                                unselectedTextColor = TextGraySecondary
                            )
                        )

                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { viewModel.setSelectedTab(2) },
                            icon = { Icon(Icons.Default.PersonSearch, contentDescription = "Discover") },
                            label = { Text("Discover") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldOnPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldPrimary,
                                unselectedIconColor = TextGraySecondary,
                                unselectedTextColor = TextGraySecondary
                            )
                        )

                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { viewModel.setSelectedTab(3) },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                            label = { Text("Profile") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldOnPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldPrimary,
                                unselectedIconColor = TextGraySecondary,
                                unselectedTextColor = TextGraySecondary
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(NavyDarkBackground)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Real-Time In-App Notification Banner
                    NotificationBanner(
                        notification = inAppNotification,
                        onClick = { viewModel.setSelectedTab(0) }
                    )

                    // Tab Navigation Router
                    when (selectedTab) {
                        0 -> ChatListScreen(
                            chats = chats,
                            searchQuery = searchQuery,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onOpenChat = viewModel::openChat,
                            onCreateGroupClick = { viewModel.openAddContactOrGroupModal(1) },
                            onAddContactClick = { viewModel.openAddContactOrGroupModal(0) }
                        )
                        1 -> CallsScreen(
                            contacts = contacts,
                            onStartCall = viewModel::startCall
                        )
                        2 -> ContactsScreen(
                            contacts = contacts,
                            searchQuery = searchQuery,
                            searchResults = searchResults,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onStartDirectChat = viewModel::initiateDirectChatWithUser,
                            onAddContactOrGroupClick = { viewModel.openAddContactOrGroupModal(0) }
                        )
                        3 -> ProfileScreen(
                            currentUser = currentUser,
                            isOfflineMode = isOfflineMode,
                            onToggleOfflineMode = viewModel::toggleOfflineMode,
                            onOpenWebSyncManager = { viewModel.isWebSyncManagerOpen.value = true },
                            onOpenSecurityKeyInspector = { viewModel.isSecurityVerificationOpen.value = true },
                            onSaveProfile = viewModel::updateProfile
                        )
                    }
                }

                // Active Chat Screen Overlay
                if (selectedChatId != null && activeChat != null) {
                    ActiveChatScreen(
                        chat = activeChat!!,
                        messages = activeMessages,
                        currentUser = currentUser,
                        onBackClick = viewModel::closeChat,
                        onSendMessage = viewModel::sendMessage,
                        onStartVoiceCall = {
                            viewModel.startCall(activeChat!!.title, Math.abs(activeChat!!.chatId.hashCode()) % 6, com.example.ui.viewmodel.CallType.VOICE)
                        },
                        onStartVideoCall = {
                            viewModel.startCall(activeChat!!.title, Math.abs(activeChat!!.chatId.hashCode()) % 6, com.example.ui.viewmodel.CallType.VIDEO)
                        },
                        onVerifySecurityClick = { viewModel.isSecurityVerificationOpen.value = true },
                        onOpenGroupSettingsClick = {
                            viewModel.loadGroupMembers(activeChat!!.chatId)
                            viewModel.isGroupSettingsOpen.value = true
                        }
                    )
                }

                // Call Overlay Screen
                activeCallState?.let { call ->
                    CallScreenOverlay(
                        callState = call,
                        onToggleMute = viewModel::toggleMute,
                        onToggleVideo = viewModel::toggleVideo,
                        onToggleSpeaker = viewModel::toggleSpeaker,
                        onToggleScreenShare = viewModel::toggleScreenSharing,
                        onEndCall = viewModel::endCall
                    )
                }
            }
        }

        // Modals & Dialogs
        if (isAddContactOrGroupOpen) {
            AddContactOrGroupModal(
                contacts = contacts,
                initialTab = addModalInitialTab,
                onDismiss = viewModel::closeAddContactOrGroupModal,
                onAddContactAndStartChat = viewModel::addContactByIdOrUsernameAndStartChat,
                onCreateGroup = viewModel::createGroupChat,
                onLookupUser = { query -> viewModel.findUserByIdOrUsername(query) }
            )
        }

        if (isGroupCreationOpen) {
            CreateGroupDialog(
                contacts = contacts,
                onDismiss = { viewModel.isGroupCreationOpen.value = false },
                onCreateGroup = viewModel::createGroupChat
            )
        }

        if (isSecurityVerificationOpen) {
            SecurityVerificationDialog(
                currentUser = currentUser,
                peerUser = contacts.firstOrNull(),
                onDismiss = { viewModel.isSecurityVerificationOpen.value = false }
            )
        }

        if (isWebSyncManagerOpen) {
            WebSyncManagerDialog(
                linkedDevices = linkedDevices,
                onDismiss = { viewModel.isWebSyncManagerOpen.value = false },
                onLinkNewDevice = viewModel::linkNewWebBrowserDevice,
                onRevokeDevice = viewModel::revokeWebDevice
            )
        }

        if (isGroupSettingsOpen && activeChat != null) {
            GroupSettingsDialog(
                chat = activeChat!!,
                groupMembers = groupMembers,
                contacts = contacts,
                currentUser = currentUser,
                onDismiss = { viewModel.isGroupSettingsOpen.value = false },
                onUpdateGroup = { title, icon -> viewModel.updateGroupDetails(activeChat!!.chatId, title, icon) },
                onAddMember = { userId -> viewModel.addGroupMember(activeChat!!.chatId, userId) },
                onRemoveMember = { userId -> viewModel.removeGroupMember(activeChat!!.chatId, userId) }
            )
        }
    }
}
