package com.example.malawiserviceconnect1.ui.provider

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.ui.customer.Badge
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun ProviderAvailabilityPage(isDarkMode: Boolean) {
    var monActive by remember { mutableStateOf(true) }
    var tueActive by remember { mutableStateOf(true) }
    var wedActive by remember { mutableStateOf(true) }
    var thuActive by remember { mutableStateOf(true) }
    var friActive by remember { mutableStateOf(true) }
    var satActive by remember { mutableStateOf(true) }
    var sunActive by remember { mutableStateOf(false) }

    var blockDate by remember { mutableStateOf("10 October 2026") }
    var blockTimeRange by remember { mutableStateOf("11:00 AM - 13:00 PM") }
    var blockReason by remember { mutableStateOf("Private emergency repair off-platform") }
    var showBlockSavedMsg by remember { mutableStateOf(false) }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("PROVIDER PORTAL", fontSize = 11.sp, color = AccentBlue, fontWeight = FontWeight.Bold)
            }
            Text("Manage Availability", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text("Control your working hours and block slots for external jobs", fontSize = 12.sp, color = SoftIceBlue)
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AccentBlue.copy(alpha = 0.15f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).background(AccentBlue, RoundedCornerShape(4.dp)))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Calendar Synced: Africa/Blantyre (GMT+2)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentBlue.copy(alpha = 0.2f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Auto-Booking Protection", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textColor)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Accepted platform bookings automatically lock calendar slots to prevent double-booking. When you confirm work with clients across Lilongwe, Blantyre, or Zomba, client dispatch time is preserved.",
                            fontSize = 12.sp,
                            color = textColor.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Weekly Working Hours", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                        Badge("Standard Shift")
                    }
                    Text("Configure standard hours for customer bookings", fontSize = 11.sp, color = MutedText)

                    Spacer(modifier = Modifier.height(16.dp))

                    AvailabilityDayRow("Monday", monActive, "08:00", "17:00", "Active", isDarkMode) { monActive = it }
                    AvailabilityDayRow("Tuesday", tueActive, "08:00", "17:00", "Active", isDarkMode) { tueActive = it }
                    AvailabilityDayRow("Wednesday", wedActive, "08:00", "17:00", "Active", isDarkMode) { wedActive = it }
                    AvailabilityDayRow("Thursday", thuActive, "08:00", "17:00", "Active", isDarkMode) { thuActive = it }
                    AvailabilityDayRow("Friday", friActive, "08:00", "17:00", "Active", isDarkMode) { friActive = it }
                    AvailabilityDayRow("Saturday", satActive, "08:00", "13:00", "Half Day", isDarkMode) { satActive = it }
                    AvailabilityDayRow("Sunday", sunActive, "08:00", "17:00", "Unavailable", isDarkMode) { sunActive = it }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Block Time for Private / External Work", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                    Text("Prevent customer bookings during off-platform jobs", fontSize = 12.sp, color = MutedText)

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = blockDate,
                        onValueChange = { blockDate = it },
                        label = { Text("Date", color = Color.DarkGray) },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = AccentBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                            focusedLabelColor = White, unfocusedLabelColor = Color.DarkGray
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = blockTimeRange,
                        onValueChange = { blockTimeRange = it },
                        label = { Text("Time Range", color = Color.DarkGray) },
                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = AccentBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                            focusedLabelColor = White, unfocusedLabelColor = Color.DarkGray
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = blockReason,
                        onValueChange = { blockReason = it },
                        label = { Text("Blocking Reason", color = Color.DarkGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                            focusedLabelColor = White, unfocusedLabelColor = Color.DarkGray
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showBlockSavedMsg = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = NavyDeep)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ Block Time Slot / Save Availability", color = NavyDeep, fontWeight = FontWeight.Bold)
                    }

                    if (showBlockSavedMsg) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Availability settings updated successfully!", color = AccentBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AvailabilityDayRow(
    dayName: String,
    isActive: Boolean,
    startTime: String,
    endTime: String,
    badgeText: String,
    isDarkMode: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val textColor = if (isDarkMode) White else DarkText
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = isActive,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(checkedThumbColor = AccentBlue)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(dayName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
            }
            Badge(badgeText)
        }
        if (isActive) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = White,
                    border = BorderStroke(1.dp, MutedText),
                    modifier = Modifier.weight(1f).height(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(startTime, color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("-", color = textColor, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = White,
                    border = BorderStroke(1.dp, MutedText),
                    modifier = Modifier.weight(1f).height(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(endTime, color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
