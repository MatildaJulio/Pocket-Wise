package com.example.malawiserviceconnect1.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.AdminUserAccount
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryProvidersPage(
    categoryTitle: String,
    onBack: () -> Unit,
    onNavigateToProviderProfile: (String) -> Unit,
    onNavigateToBooking: (String, String) -> Unit,
    isDarkMode: Boolean
) {
    var isLoading by remember { mutableStateOf(true) }
    val providersList = remember { mutableStateListOf<AdminUserAccount>() }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(categoryTitle) {
        isLoading = true
        val registration = FirebaseRepository.listenToUserAccounts { allUsers ->
            providersList.clear()
            providersList.addAll(allUsers.filter { u ->
                val isProv = u.role.contains("PROVIDER", ignoreCase = true) || u.role.contains("SERVICE", ignoreCase = true)
                // Filter by trade category (case-insensitive) or allow unverified/verified
                isProv && (!u.isBanned)
            })
            isLoading = false
        }
        onDispose { registration.remove() }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$categoryTitle Providers", fontWeight = FontWeight.Bold, color = PumpkinOrange) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PumpkinOrange)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surface)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(if (isDarkMode) NavyDeep else SoftIceBlue)
                .padding(16.dp)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PumpkinOrange)
                }
            } else if (errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(errorMessage ?: "Error loading providers", color = Color.Red, fontSize = 14.sp)
                }
            } else if (providersList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No providers registered in $categoryTitle yet.", color = MutedText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(providersList) { p ->
                        val isVerified = p.verificationStatus.equals("Verified", ignoreCase = true)
                        val ratingStr = if (p.ratingCount > 0) {
                            val avg = String.format("%.1f", p.ratingSum / p.ratingCount)
                            "$avg (${p.ratingCount} reviews)"
                        } else {
                            "No ratings yet"
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = PumpkinOrange,
                                            modifier = Modifier.size(50.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(p.name.take(2).uppercase(), color = White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(p.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                                                if (isVerified) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(Icons.Default.Verified, contentDescription = "Verified", tint = AccentBlue, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            Text(categoryTitle, fontSize = 12.sp, color = PumpkinOrange, fontWeight = FontWeight.SemiBold)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = PumpkinOrange, modifier = Modifier.size(14.dp))
                                                Text(" $ratingStr • District: ${p.district.ifEmpty { "Blantyre" }}", fontSize = 12.sp, color = MutedText)
                                            }
                                        }
                                    }
                                    Badge(if (isVerified) "Verified" else "Pending")
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onNavigateToProviderProfile(p.id) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("View Profile", color = textColor)
                                    }
                                    Button(
                                        onClick = { onNavigateToBooking(p.id, "S_${p.id}") },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Book", color = White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
