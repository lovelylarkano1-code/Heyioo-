package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UserEntity
import com.example.ui.components.AvatarView
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyCardContainer
import com.example.ui.theme.NavyDarkBackground
import com.example.ui.theme.NavyGlassCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextGrayMuted
import com.example.ui.theme.TextGraySecondary
import com.example.ui.theme.TextWhitePrimary

@Composable
fun ProfileScreen(
    currentUser: UserEntity?,
    isOfflineMode: Boolean,
    onToggleOfflineMode: () -> Unit,
    onOpenWebSyncManager: () -> Unit,
    onOpenSecurityKeyInspector: () -> Unit,
    onSaveProfile: (displayName: String, username: String, status: String, avatarPreset: Int) -> Unit
) {
    var displayName by remember(currentUser) { mutableStateOf(currentUser?.displayName ?: "") }
    var username by remember(currentUser) { mutableStateOf(currentUser?.username ?: "") }
    var status by remember(currentUser) { mutableStateOf(currentUser?.status ?: "") }
    var avatarPreset by remember(currentUser) { mutableStateOf(currentUser?.avatarPreset ?: 0) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Header Avatar
            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                AvatarView(
                    name = displayName.ifEmpty { "Cipher" },
                    size = 90.dp,
                    presetIndex = avatarPreset,
                    isOnline = true
                )
            }

            Text(
                text = currentUser?.userId ?: "USR-ME-9021",
                color = CyanSecondary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Avatar Preset Color Selection
            Text(
                text = "Avatar Color Theme",
                color = TextGraySecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 6.dp)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(AvatarColors) { index, color ->
                    val isSelected = avatarPreset == index
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                2.dp,
                                if (isSelected) TextWhitePrimary else Color.Transparent,
                                CircleShape
                            )
                            .clickable { avatarPreset = index },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Customizable Fields
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Display Name", color = TextGraySecondary) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhitePrimary,
                    unfocusedTextColor = TextWhitePrimary,
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = TextGraySecondary.copy(alpha = 0.3f),
                    focusedContainerColor = NavyCardContainer,
                    unfocusedContainerColor = NavyCardContainer
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Unique Username (@handle)", color = TextGraySecondary) },
                supportingText = { Text("Must be entirely unique across the platform", color = EmeraldPrimary, fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhitePrimary,
                    unfocusedTextColor = TextWhitePrimary,
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = TextGraySecondary.copy(alpha = 0.3f),
                    focusedContainerColor = NavyCardContainer,
                    unfocusedContainerColor = NavyCardContainer
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = status,
                onValueChange = { status = it },
                label = { Text("Status Update", color = TextGraySecondary) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhitePrimary,
                    unfocusedTextColor = TextWhitePrimary,
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = TextGraySecondary.copy(alpha = 0.3f),
                    focusedContainerColor = NavyCardContainer,
                    unfocusedContainerColor = NavyCardContainer
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onSaveProfile(displayName, username, status, avatarPreset) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save",
                    tint = EmeraldOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Profile Changes", color = EmeraldOnPrimary, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Cards: Web Sync, E2EE Keys, Offline Caching
            Text(
                text = "Security & Network Settings",
                color = TextWhitePrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Web Sync Manager Card
            ProfileSettingCard(
                icon = Icons.Default.Computer,
                title = "Linked Web Browsers & Devices",
                subtitle = "Manage desktop web sessions & QR synchronization",
                accentColor = CyanSecondary,
                onClick = onOpenWebSyncManager
            )

            Spacer(modifier = Modifier.height(10.dp))

            // E2EE Keys Inspector
            ProfileSettingCard(
                icon = Icons.Default.Key,
                title = "E2EE Security Keypair & Safety Numbers",
                subtitle = "Inspect RSA-2048 & AES-256 fingerprint keys",
                accentColor = EmeraldPrimary,
                onClick = onOpenSecurityKeyInspector
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Offline Caching Switch Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCardContainer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.OfflinePin,
                            contentDescription = "Offline Cache",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offline Message Caching (Room DB)",
                            color = TextWhitePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isOfflineMode) "Offline Mode Active (Local Encrypted Cache)" else "Real-Time Network Sync Active",
                            color = if (isOfflineMode) EmeraldPrimary else TextGraySecondary,
                            fontSize = 11.sp
                        )
                    }

                    Switch(
                        checked = isOfflineMode,
                        onCheckedChange = { onToggleOfflineMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = EmeraldPrimary,
                            checkedTrackColor = EmeraldPrimary.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ProfileSettingCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCardContainer)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextWhitePrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = TextGraySecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
