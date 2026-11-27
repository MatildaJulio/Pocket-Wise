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
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.ProviderCatalogService
import com.example.malawiserviceconnect1.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderProfilePage(
    providerUid: String,
    onBack: () -> Unit,
    onBookService: (String, String) -> Unit, // providerUid, serviceId
    onOpenChat: (String, String) -> Unit, // providerUid, providerName
    isDarkMode: Boolean
) {
    var isLoading by remember { mutableStateOf(true) }
    var providerName by remember { mutableStateOf("Service Provider") }
    var providerDistrict by remember { mutableStateOf("Blantyre") }
    var providerTrade by remember { mutableStateOf("General Trade") }
    var verificationStatus by remember { mutableStateOf("Pending") }
    var ratingSum by remember { mutableStateOf(0.0) }
    var ratingCount by remember { mutableStateOf(0) }

    val catalogServices = remember { mutableStateListOf<ProviderCatalogService>() }

    DisposableEffect(providerUid) {
        isLoading = true
        val db = FirebaseFirestore.getInstance()
        val userReg = db.collection("users").document(providerUid).addSnapshotListener { snapshot, _ ->
            if (snapshot != null && snapshot.exists()) {
                providerName = snapshot.getString("name") ?: "Service Provider"
                providerDistrict = snapshot.getString("district") ?: "Blantyre"
                providerTrade = snapshot.getString("trade") ?: "General Trade"
                verificationStatus = snapshot.getString("verificationStatus") ?: "Pending"
                ratingSum = snapshot.getDouble("ratingSum") ?: 0.0
                ratingCount = snapshot.getLong("ratingCount")?.toInt() ?: 0
            }
            isLoading = false
        }

        val catalogReg = FirebaseRepository.listenToCatalog(providerUid) { list ->
            catalogServices.clear()
            catalogServices.addAll(list)
        }

        onDispose {
            userReg.remove()
            catalogReg.remove()
        }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText
    val isVerified = verificationStatus.equals("Verified", ignoreCase = true)
    val ratingStr = if (ratingCount > 0) String.format("%.1f (%d reviews)", ratingSum / ratingCount, ratingCount) else "No ratings yet"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Provider Profile", fontWeight = FontWeight.Bold, color = PumpkinOrange) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PumpkinOrange)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surface)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PumpkinOrange)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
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
                                    modifier = Modifier.size(60.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(providerName.take(2).uppercase(), color = White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(providerName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                                        if (isVerified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = AccentBlue, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(providerTrade, fontSize = 13.sp, color = PumpkinOrange, fontWeight = FontWeight.SemiBold)
                                    Text("District: $providerDistrict", fontSize = 12.sp, color = MutedText)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = PumpkinOrange, modifier = Modifier.size(14.dp))
                                        Text(" $ratingStr", fontSize = 12.sp, color = MutedText)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onOpenChat(providerUid, providerName) },
                                            colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Message", color = White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Services Offered by $providerName", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textColor)
                }

                if (catalogServices.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.padding(24.dp)) {
                                Text("No services listed for this provider yet.", color = MutedText, fontSize = 14.sp)
                            }
                        }
                    }
                }

                items(catalogServices) { s ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(s.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(s.desc, fontSize = 12.sp, color = textColor)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Time estimation: ${s.estTime}", fontSize = 12.sp, color = MutedText)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(s.price, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PumpkinOrange)
                                Button(
                                    onClick = { onBookService(providerUid, s.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Book This Service", color = White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
