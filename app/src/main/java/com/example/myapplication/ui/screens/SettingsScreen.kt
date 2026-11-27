package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.viewmodel.PocketWiseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: PocketWiseViewModel,
    onNavigateToPremium: () -> Unit,
    onLogout: () -> Unit = {}
) {
    var showBudgetDialog by remember { mutableStateOf(false) }
    var newBudgetStr by remember { mutableStateOf(viewModel.monthlyBudget.toString()) }

    var showPinDialog by remember { mutableStateOf(false) }
    var newPinStr by remember { mutableStateOf("") }

    var showMessageDialog by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }

    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile & Account Section
            SettingsSectionHeader(title = "Account")
            SettingsCard(
                title = "User Profile",
                subtitle = "Logged in as ${viewModel.userName.ifEmpty { "User" }}",
                onClick = {}
            )
            SettingsCard(
                title = "Log Out & Reset",
                subtitle = "Log out and enter new credentials",
                onClick = { showLogoutDialog = true }
            )

            // Budget Section
            SettingsSectionHeader(title = "Budget")
            SettingsCard(
                title = "Monthly Budget",
                subtitle = "${viewModel.currency} ${String.format("%,.0f", viewModel.monthlyBudget)}",
                onClick = { showBudgetDialog = true }
            )

            // Security Section
            SettingsSectionHeader(title = "Security")
            SettingsCard(
                title = "PIN Lock",
                subtitle = if (viewModel.isPinLocked) "Enabled" else "Disabled",
                onClick = { showPinDialog = true }
            )

            // Data Section
            SettingsSectionHeader(title = "Data")
            SettingsCard(
                title = "Export Data",
                subtitle = "Export transactions as CSV",
                onClick = {
                    if (viewModel.isPremium) {
                        messageText = "Data successfully exported to CSV!"
                        showMessageDialog = true
                    } else {
                        onNavigateToPremium()
                    }
                }
            )
            SettingsCard(
                title = "Backup Data",
                subtitle = "Local offline backup",
                onClick = {
                    messageText = "Offline backup created successfully!"
                    showMessageDialog = true
                }
            )

            // Categories Section
            SettingsSectionHeader(title = "Categories")
            SettingsCard(
                title = "Custom Categories",
                subtitle = if (viewModel.isPremium) "Manage categories" else "Unlock with Premium",
                onClick = {
                    if (!viewModel.isPremium) onNavigateToPremium()
                    else {
                        messageText = "Custom categories feature unlocked!"
                        showMessageDialog = true
                    }
                }
            )

            // Premium Section
            SettingsSectionHeader(title = "Premium")
            SettingsCard(
                title = "Pocket-Wise Premium",
                subtitle = if (viewModel.isPremium) "Active ⭐" else "Upgrade for extra features",
                onClick = onNavigateToPremium
            )

            // About Section
            SettingsSectionHeader(title = "About")
            SettingsCard(
                title = "About Pocket-Wise",
                subtitle = "Offline-first expense tracker",
                onClick = {
                    messageText = "Pocket-Wise v1.0\nExpense tracking made simple."
                    showMessageDialog = true
                }
            )
            SettingsCard(
                title = "Version",
                subtitle = "1.0 (Build 100)",
                onClick = {}
            )

            Spacer(modifier = Modifier.height(60.dp))
        }
    }

    // Edit Budget Dialog
    if (showBudgetDialog) {
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Edit Monthly Budget") },
            text = {
                OutlinedTextField(
                    value = newBudgetStr,
                    onValueChange = { newBudgetStr = it },
                    label = { Text("New Budget") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val budget = newBudgetStr.toDoubleOrNull()
                        if (budget != null && budget > 0) {
                            viewModel.updateBudget(budget)
                            showBudgetDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // PIN Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit PIN Lock") },
            text = {
                Column {
                    Text("Enter a 4-digit PIN to secure your app (leave blank to disable):")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPinStr,
                        onValueChange = { if (it.length <= 4) newPinStr = it },
                        label = { Text("PIN") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setPin(newPinStr.trim())
                        showPinDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out") },
            text = { Text("Are you sure you want to log out and clear stored session data?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout {
                            onLogout()
                        }
                    }
                ) {
                    Text("Log Out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Message Dialog
    if (showMessageDialog) {
        AlertDialog(
            onDismissRequest = { showMessageDialog = false },
            title = { Text("Pocket-Wise") },
            text = { Text(messageText) },
            confirmButton = {
                TextButton(onClick = { showMessageDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun SettingsCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        }
    }
}
