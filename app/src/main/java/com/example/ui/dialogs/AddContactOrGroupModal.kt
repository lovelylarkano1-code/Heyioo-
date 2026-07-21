package com.example.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.db.UserEntity
import com.example.ui.components.AvatarView
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyCardContainer
import com.example.ui.theme.NavyDarkBackground
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextGrayMuted
import com.example.ui.theme.TextGraySecondary
import com.example.ui.theme.TextWhitePrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddContactOrGroupModal(
    contacts: List<UserEntity>,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
    onAddContactAndStartChat: (idOrUsername: String) -> Unit,
    onCreateGroup: (title: String, selectedUserIds: List<String>) -> Unit,
    onLookupUser: suspend (query: String) -> UserEntity?
) {
    var selectedTab by remember { mutableStateOf(initialTab) } // 0 = Contact, 1 = Group

    // Tab 0 State (Add Contact)
    var contactQuery by remember { mutableStateOf("") }
    var matchedUser by remember { mutableStateOf<UserEntity?>(null) }
    var isSearching by remember { mutableStateOf(false) }

    // Tab 1 State (Create Group)
    var groupTitle by remember { mutableStateOf("") }
    var memberInputQuery by remember { mutableStateOf("") }
    val selectedGroupMembers = remember { mutableStateListOf<UserEntity>() }

    // Real-time lookup for Tab 0 as user types
    LaunchedEffect(contactQuery) {
        if (contactQuery.isNotBlank()) {
            isSearching = true
            matchedUser = onLookupUser(contactQuery)
            isSearching = false
        } else {
            matchedUser = null
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EmeraldPrimary.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .testTag("add_contact_or_group_modal"),
            shape = RoundedCornerShape(24.dp),
            color = NavySurface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selectedTab == 0) Icons.Default.PersonAdd else Icons.Default.GroupAdd,
                                contentDescription = "Add Contact or Group",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (selectedTab == 0) "Add New Contact" else "Create Group Chat",
                                color = TextWhitePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Enter User ID or @username to connect",
                                color = TextGraySecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextGraySecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Segmented Tab Control
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = NavyCardContainer,
                    contentColor = EmeraldPrimary,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp)),
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = EmeraldPrimary,
                                height = 3.dp
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .padding(vertical = 10.dp)
                            .testTag("tab_add_contact"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selectedTab == 0) EmeraldPrimary else TextGraySecondary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Contact",
                                    color = if (selectedTab == 0) TextWhitePrimary else TextGraySecondary,
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    )

                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .padding(vertical = 10.dp)
                            .testTag("tab_create_group"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.GroupAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selectedTab == 1) EmeraldPrimary else TextGraySecondary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "New Group",
                                    color = if (selectedTab == 1) TextWhitePrimary else TextGraySecondary,
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Content
                if (selectedTab == 0) {
                    // TAB 0: ADD CONTACT / DIRECT CHAT
                    Column {
                        OutlinedTextField(
                            value = contactQuery,
                            onValueChange = { contactQuery = it },
                            label = { Text("User ID, @username, or Name", color = TextGraySecondary) },
                            placeholder = { Text("e.g. USR-ELENA-01 or @marcus_dev", color = TextGrayMuted, fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.PersonSearch,
                                    contentDescription = null,
                                    tint = EmeraldPrimary
                                )
                            },
                            trailingIcon = {
                                if (contactQuery.isNotEmpty()) {
                                    IconButton(onClick = { contactQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = TextGraySecondary
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_input_field"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhitePrimary,
                                unfocusedTextColor = TextWhitePrimary,
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = TextGraySecondary.copy(alpha = 0.4f),
                                focusedContainerColor = NavyCardContainer,
                                unfocusedContainerColor = NavyCardContainer
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Suggestion Chips from Network Directory
                        Text(
                            text = "Quick Directory Suggestions:",
                            color = TextGraySecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val suggestions = listOf("USR-ELENA-01", "@marcus_dev", "USR-SOPHIA-03", "USR-KAI-04")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(suggestions) { sugg ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(NavyCardContainer)
                                        .border(1.dp, CyanSecondary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                        .clickable { contactQuery = sugg }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = sugg,
                                        color = CyanSecondary,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Live User Match Card Preview
                        if (contactQuery.isNotBlank()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = NavyDarkBackground)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AvatarView(
                                        name = matchedUser?.displayName ?: contactQuery,
                                        size = 46.dp,
                                        presetIndex = matchedUser?.avatarPreset ?: 1,
                                        isOnline = matchedUser?.isOnline ?: true
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = matchedUser?.displayName ?: contactQuery,
                                                color = TextWhitePrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Default.Shield,
                                                contentDescription = "Verified E2EE",
                                                tint = EmeraldPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }

                                        Text(
                                            text = matchedUser?.let { "${it.username} • ${it.userId}" }
                                                ?: (if (contactQuery.startsWith("@")) contactQuery else "@${contactQuery.lowercase()}"),
                                            color = CyanSecondary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )

                                        Text(
                                            text = matchedUser?.status ?: "🔐 E2EE Verified Identity Node",
                                            color = TextGraySecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        } else {
                            // Empty state guidance
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .background(NavyDarkBackground, RoundedCornerShape(16.dp))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.PersonSearch,
                                        contentDescription = null,
                                        tint = TextGrayMuted,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Type a User ID or @username above to look up peer",
                                        color = TextGraySecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Action Button
                        Button(
                            onClick = {
                                if (contactQuery.isNotBlank()) {
                                    onAddContactAndStartChat(contactQuery)
                                }
                            },
                            enabled = contactQuery.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_chat_action_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = null,
                                tint = EmeraldOnPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Add Contact & Start Direct Chat",
                                color = EmeraldOnPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // TAB 1: CREATE GROUP CHAT
                    Column {
                        OutlinedTextField(
                            value = groupTitle,
                            onValueChange = { groupTitle = it },
                            label = { Text("Group Title", color = TextGraySecondary) },
                            placeholder = { Text("e.g. Cypher Core Squad 🛡️", color = TextGrayMuted, fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("group_title_input_field"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhitePrimary,
                                unfocusedTextColor = TextWhitePrimary,
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = TextGraySecondary.copy(alpha = 0.4f),
                                focusedContainerColor = NavyCardContainer,
                                unfocusedContainerColor = NavyCardContainer
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Add Member Input by User ID or Handle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = memberInputQuery,
                                onValueChange = { memberInputQuery = it },
                                label = { Text("Add by ID or @username", color = TextGraySecondary) },
                                placeholder = { Text("USR-KAI-04 or @sophia_ai", color = TextGrayMuted, fontSize = 11.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("group_member_input_field"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextWhitePrimary,
                                    unfocusedTextColor = TextWhitePrimary,
                                    focusedBorderColor = EmeraldPrimary,
                                    unfocusedBorderColor = TextGraySecondary.copy(alpha = 0.4f),
                                    focusedContainerColor = NavyCardContainer,
                                    unfocusedContainerColor = NavyCardContainer
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    if (memberInputQuery.isNotBlank()) {
                                        val query = memberInputQuery.trim()
                                        val found = contacts.find {
                                            it.userId.equals(query, ignoreCase = true) ||
                                                    it.username.equals(query, ignoreCase = true) ||
                                                    it.displayName.contains(query, ignoreCase = true)
                                        }
                                        val userToAdd = found ?: UserEntity(
                                            userId = if (query.startsWith("USR-")) query.uppercase() else "USR-${query.uppercase().take(6)}-99",
                                            username = if (query.startsWith("@")) query else "@${query.lowercase()}",
                                            displayName = query.replace("USR-", "").replace("@", "").capitalize(),
                                            status = "🔐 E2EE Group Member",
                                            avatarPreset = (1..5).random(),
                                            publicKeyPem = "",
                                            safetyNumber = ""
                                        )

                                        if (!selectedGroupMembers.any { it.userId == userToAdd.userId }) {
                                            selectedGroupMembers.add(userToAdd)
                                        }
                                        memberInputQuery = ""
                                    }
                                },
                                enabled = memberInputQuery.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .padding(top = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Member",
                                    tint = EmeraldOnPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Member Picker Chips from Existing Directory
                        Text(
                            text = "Tap to add existing directory contacts:",
                            color = TextGraySecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(contacts) { contact ->
                                val isAlreadyAdded = selectedGroupMembers.any { it.userId == contact.userId }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isAlreadyAdded) EmeraldPrimary.copy(alpha = 0.2f) else NavyCardContainer)
                                        .border(
                                            1.dp,
                                            if (isAlreadyAdded) EmeraldPrimary else CyanSecondary.copy(alpha = 0.3f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            if (isAlreadyAdded) {
                                                selectedGroupMembers.removeAll { it.userId == contact.userId }
                                            } else {
                                                selectedGroupMembers.add(contact)
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AvatarView(name = contact.displayName, size = 20.dp, presetIndex = contact.avatarPreset)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = contact.displayName,
                                            color = if (isAlreadyAdded) EmeraldPrimary else TextWhitePrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (isAlreadyAdded) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = EmeraldPrimary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Selected Members List Chips Container
                        Text(
                            text = "Selected Group Members (${selectedGroupMembers.size}):",
                            color = TextWhitePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 70.dp, max = 130.dp)
                                .background(NavyDarkBackground, RoundedCornerShape(12.dp))
                                .padding(8.dp)
                        ) {
                            if (selectedGroupMembers.isEmpty()) {
                                Text(
                                    text = "No members added yet. Type a User ID / @username or select from above.",
                                    color = TextGrayMuted,
                                    fontSize = 11.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    selectedGroupMembers.forEach { member ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(NavyCardContainer)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                AvatarView(name = member.displayName, size = 20.dp, presetIndex = member.avatarPreset)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = member.displayName,
                                                    color = TextWhitePrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                IconButton(
                                                    onClick = { selectedGroupMembers.remove(member) },
                                                    modifier = Modifier.size(18.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Remove",
                                                        tint = TextGraySecondary,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Create Group Action Button
                        Button(
                            onClick = {
                                if (groupTitle.isNotBlank()) {
                                    onCreateGroup(groupTitle, selectedGroupMembers.map { it.userId })
                                }
                            },
                            enabled = groupTitle.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_group_action_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                tint = EmeraldOnPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Create Encrypted Group Chat",
                                color = EmeraldOnPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
