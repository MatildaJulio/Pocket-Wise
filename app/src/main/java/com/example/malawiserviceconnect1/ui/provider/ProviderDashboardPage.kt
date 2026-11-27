package com.example.malawiserviceconnect1.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.BookingItem
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.ui.customer.Badge
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun ProviderDashboardPage(
    bookings: List<BookingItem>,
    onGoToBookings: () -> Unit,
    isDarkMode: Boolean
) {
    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    val profile = FirebaseRepository.currentUserProfile
    val providerName = profile?.name.orEmpty().ifEmpty { "Service Provider" }
    val verificationStatus = profile?.verificationStatus.orEmpty().ifEmpty { "Pending" }
    val isVerified = verificationStatus.equals("Verified", ignoreCase = true)

    LaunchedEffect(Unit) {
        val uid = profile?.id.orEmpty()
        if (uid.isNotEmpty()) {
            FirebaseRepository.markFirstVisitCompleted(uid)
        }
    }

    val pendingBookings = bookings.filter { it.status.equals("Pending", ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDarkMode) NavyDeep else SoftIceBlue)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PumpkinOrange,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(providerName.take(2).uppercase(), color = White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            val isFirst = profile?.isFirstVisit ?: true
                            val greeting = if (isFirst) "Welcome" else "Welcome back"
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("$greeting, $providerName!", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                                if (isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Badge(verificationStatus)
                        }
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
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("How to Use Provider Portal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                    UserGuideStep("1. Complete Verification", "Submit your TEVETA/ID documents. Admins will review and approve your account.")
                    UserGuideStep("2. Manage Services", "Add or update services and pricing in your Services Catalog tab.")
                    UserGuideStep("3. Accept Bookings", "Review incoming customer booking requests and accept or decline them.")
                    UserGuideStep("4. Chat & Deliver", "Once accepted, communicate with customers via secure in-app messaging and complete jobs.")
                }
            }
        }

        item {
            Text("Pending Booking Requests (${pendingBookings.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
        }

        if (pendingBookings.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text("No pending booking requests.", color = MutedText, fontSize = 14.sp)
                    }
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("You have ${pendingBookings.size} pending booking request(s) awaiting your response.", fontSize = 13.sp, color = textColor)
                        Button(
                            onClick = onGoToBookings,
                            colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Go to Bookings Page to Action Requests", color = White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserGuideStep(title: String, desc: String) {
    Column {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PumpkinOrange)
        Text(desc, fontSize = 11.sp, color = MutedText)
    }
}
