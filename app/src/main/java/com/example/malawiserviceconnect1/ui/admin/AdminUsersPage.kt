package com.example.malawiserviceconnect1.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.AdminUserAccount
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.ReportItem
import com.example.malawiserviceconnect1.ui.customer.Badge
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun AdminUsersPage(
    usersList: MutableList<AdminUserAccount>,
    isDarkMode: Boolean
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var reportDialogTarget by remember { mutableStateOf<AdminUserAccount?>(null) }
    val reportsList = remember { mutableStateListOf<ReportItem>() }

    DisposableEffect(Unit) {
        val reg = FirebaseRepository.listenToReports { list ->
            reportsList.clear()
            reportsList.addAll(list)
        }
        onDispose { reg.remove() }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    val categories = listOf("All", "Clients", "Service Providers", "Admins")

    val categoryFiltered = usersList.filter { u ->
        when (selectedCategory) {
            "Clients" -> u.role.contains("CLIENT", ignoreCase = true)
            "Service Providers" -> u.role.contains("SERVICE_PROVIDER", ignoreCase = true) || u.role.contains("PROVIDER", ignoreCase = true)
            "Admins" -> u.role.contains("ADMIN", ignoreCase = true)
            else -> true
        }
    }

    val filteredUsers = categoryFiltered.filter { u ->
        u.name.contains(searchQuery, ignoreCase = true) || u.email.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("User Accounts & Reports Management", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text("Search, inspect complaints, and ban/delete client or provider accounts", fontSize = 12.sp, color = SoftIceBlue)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search users by name or email", color = Color.DarkGray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AccentBlue) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = White, unfocusedContainerColor = White,
                        focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                        focusedLabelColor = White, unfocusedLabelColor = Color.DarkGray
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) NavyDeep else textColor) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentBlue,
                                containerColor = if (isDarkMode) NavyDark else Color.LightGray.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text("No registered user accounts found in $selectedCategory.", color = MutedText, fontSize = 14.sp)
                    }
                }
            }
        }

        items(filteredUsers) { u ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(u.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                        Badge(if (u.isBanned) "BANNED" else u.role)
                    }
                    Text("${u.email} • District: ${u.district}", fontSize = 12.sp, color = MutedText)
                    Text("Complaints/Reports Received: ${u.reportsCount}", fontSize = 12.sp, color = AccentBlue)

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val newBanState = !u.isBanned
                                val index = usersList.indexOfFirst { it.id == u.id }
                                if (index != -1) {
                                    usersList[index] = u.copy(isBanned = newBanState)
                                } else {
                                    u.isBanned = newBanState
                                }
                                FirebaseRepository.updateUserBanStatus(u.id, newBanState) {}
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (u.isBanned) AccentBlue else Color.Red),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (u.isBanned) "Unban User" else "Ban User", color = if (u.isBanned) NavyDeep else White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val targetId = u.id
                                usersList.remove(u)
                                FirebaseRepository.deleteUserAccount(targetId) {}
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Delete Account", color = Color.Red)
                        }
                        OutlinedButton(
                            onClick = { reportDialogTarget = u },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("View Reports (${reportsList.count { it.reportedUid == u.id }})", color = textColor)
                        }
                    }
                }
            }
        }
    }

    reportDialogTarget?.let { uTarget ->
        val userReports = reportsList.filter { it.reportedUid == uTarget.id }
        AlertDialog(
            onDismissRequest = { reportDialogTarget = null },
            title = { Text("Reports & Complaints for ${uTarget.name}", color = DarkText, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (userReports.isEmpty()) {
                        Text("No specific reports logged for this user.", fontSize = 13.sp, color = DarkText)
                    } else {
                        userReports.forEach { rep ->
                            Text("• Reason: ${rep.reason} (Booking ID: ${rep.bookingId})", fontSize = 13.sp, color = DarkText)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { reportDialogTarget = null }, colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)) {
                    Text("Close", color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = White
        )
    }
}
