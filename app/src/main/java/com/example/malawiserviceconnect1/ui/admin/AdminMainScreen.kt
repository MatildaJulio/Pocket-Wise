package com.example.malawiserviceconnect1.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.AdminUserAccount
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.PendingVettingProvider
import com.example.malawiserviceconnect1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(
    onLogout: () -> Unit,
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showAdminNotifDialog by remember { mutableStateOf(false) }

    val pendingVettingList = remember { mutableStateListOf<PendingVettingProvider>() }
    val userAccountsList = remember { mutableStateListOf<AdminUserAccount>() }

    DisposableEffect(Unit) {
        val vettingRegistration = FirebaseRepository.listenToPendingVettings { updatedList ->
            pendingVettingList.clear()
            pendingVettingList.addAll(updatedList)
        }
        val usersRegistration = FirebaseRepository.listenToUserAccounts { updatedList ->
            userAccountsList.clear()
            userAccountsList.addAll(updatedList)
        }
        onDispose {
            vettingRegistration.remove()
            usersRegistration.remove()
        }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    Scaffold(
        topBar = {
            Surface(
                color = surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Malawi Service Connect - Admin Portal", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (isDarkMode) AccentBlue else NavyDark)
                    IconButton(onClick = { showAdminNotifDialog = true }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Admin Notifications", tint = if (isDarkMode) AccentBlue else NavyDark)
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = "Vetting") },
                    label = { Text("Vetting", fontSize = 10.sp, color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentBlue, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Users & Reports") },
                    label = { Text("Users", fontSize = 10.sp, color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentBlue, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", fontSize = 10.sp, color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentBlue, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(if (isDarkMode) NavyDeep else SoftIceBlue)) {
            when (selectedTab) {
                0 -> AdminVettingPage(vettingList = pendingVettingList, isDarkMode = isDarkMode)
                1 -> AdminUsersPage(usersList = userAccountsList, isDarkMode = isDarkMode)
                2 -> AdminSettingsPage(onLogout = onLogout, isDarkMode = isDarkMode, onToggleTheme = onToggleTheme)
            }
        }

        if (showAdminNotifDialog) {
            AlertDialog(
                onDismissRequest = { showAdminNotifDialog = false },
                title = { Text("Admin Notifications", color = DarkText, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No new notifications.", fontSize = 13.sp, color = DarkText)
                    }
                },
                confirmButton = {
                    Button(onClick = { showAdminNotifDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)) {
                        Text("Close", color = NavyDeep, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = White
            )
        }
    }
}
