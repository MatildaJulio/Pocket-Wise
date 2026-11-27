package com.example.malawiserviceconnect1.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CarRepair
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.AdminUserAccount
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.ServiceCategoryItem
import com.example.malawiserviceconnect1.data.malawiDistricts
import com.example.malawiserviceconnect1.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardPage(
    userName: String,
    userDistrict: String,
    welcomeText: String,
    findText: String,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToProviderProfile: (String) -> Unit,
    onNavigateToBooking: (String, String) -> Unit,
    onGoToSearch: () -> Unit,
    isDarkMode: Boolean
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf(userDistrict) }
    var districtExpanded by remember { mutableStateOf(false) }

    val allProviders = remember { mutableStateListOf<AdminUserAccount>() }
    DisposableEffect(Unit) {
        val reg = FirebaseRepository.listenToUserAccounts { list ->
            allProviders.clear()
            allProviders.addAll(list.filter { it.role.contains("PROVIDER", ignoreCase = true) || it.role.contains("SERVICE", ignoreCase = true) })
        }
        onDispose { reg.remove() }
    }

    val listState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    LaunchedEffect(Unit) {
        val uid = FirebaseRepository.currentUserProfile?.id.orEmpty()
        if (uid.isNotEmpty()) {
            FirebaseRepository.markFirstVisitCompleted(uid)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(listState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val isFirst = FirebaseRepository.currentUserProfile?.isFirstVisit ?: true
                    val greeting = if (isFirst) "Welcome" else "Welcome back"
                    Text("$greeting, $userName!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("District: $selectedDistrict", fontSize = 13.sp, color = PumpkinOrange)
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(findText, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search service or trade (e.g. Plumbing)", color = Color.DarkGray) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PumpkinOrange) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                            focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedDistrict,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select District", color = Color.DarkGray) },
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = PumpkinOrange) },
                            trailingIcon = {
                                IconButton(onClick = { districtExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = NavyDeep)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = White, unfocusedContainerColor = White,
                                focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                                focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                            )
                        )
                        DropdownMenu(
                            expanded = districtExpanded,
                            onDismissRequest = { districtExpanded = false },
                            modifier = Modifier.background(White)
                        ) {
                            malawiDistricts.forEach { dist ->
                                DropdownMenuItem(
                                    text = { Text(dist, color = Color.Black, fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        selectedDistrict = dist
                                        districtExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onGoToSearch,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Search", fontWeight = FontWeight.Bold, color = White)
                        }
                        OutlinedButton(
                            onClick = onGoToSearch,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Browse")
                        }
                    }
                }
            }

            Column {
                Text("Service Categories", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(12.dp))

                val categories = listOf(
                    ServiceCategoryItem("Plumbing", "${allProviders.count { it.trade.contains("Plumbing", ignoreCase = true) || it.name.contains("Plumbing", ignoreCase = true) }} providers", Icons.Default.Plumbing),
                    ServiceCategoryItem("Electrical", "${allProviders.count { it.trade.contains("Electrical", ignoreCase = true) }} providers", Icons.Default.ElectricalServices),
                    ServiceCategoryItem("Cleaning", "${allProviders.count { it.trade.contains("Cleaning", ignoreCase = true) }} providers", Icons.Default.CleaningServices),
                    ServiceCategoryItem("Tailoring", "${allProviders.count { it.trade.contains("Tailoring", ignoreCase = true) }} providers", Icons.Default.Checkroom),
                    ServiceCategoryItem("Mechanics", "${allProviders.count { it.trade.contains("Mechanics", ignoreCase = true) }} providers", Icons.Default.CarRepair),
                    ServiceCategoryItem("Carpentry", "${allProviders.count { it.trade.contains("Carpentry", ignoreCase = true) }} providers", Icons.Default.Handyman),
                    ServiceCategoryItem("Painting", "${allProviders.count { it.trade.contains("Painting", ignoreCase = true) }} providers", Icons.Default.FormatPaint),
                    ServiceCategoryItem("Beauty", "${allProviders.count { it.trade.contains("Beauty", ignoreCase = true) }} providers", Icons.Default.Face)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.height(180.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    userScrollEnabled = false
                ) {
                    items(categories) { cat ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = surface),
                            modifier = Modifier.fillMaxSize(),
                            onClick = { onNavigateToCategory(cat.title) }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(cat.icon, contentDescription = null, tint = PumpkinOrange, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(cat.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textColor)
                                Text(cat.count, fontSize = 9.sp, color = PumpkinOrange)
                            }
                        }
                    }
                }
            }

            // --- How to Use This App (User Guide) ---
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("How to Use Malawi Service Connect", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                    
                    UserGuideStep("1. Search & Filter", "Enter a trade keyword or select your local district above to discover local service providers.")
                    UserGuideStep("2. Select Provider", "Inspect provider profile, services offered, pricing, and verified certifications.")
                    UserGuideStep("3. Book & Message", "Select a time slot, confirm your booking, and chat directly with the provider in real-time.")
                    UserGuideStep("4. Job Complete & Review", "Once service is complete, mark job completed and leave star feedback.")
                }
            }

            Spacer(modifier = Modifier.height(60.dp))
        }

        FloatingActionButton(
            onClick = {
                coroutineScope.launch {
                    listState.animateScrollTo(0)
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = PumpkinOrange,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Search, contentDescription = "Scroll to Top Search", tint = White)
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

@Composable
fun Badge(text: String) {
    val isAlert = text.contains("BANNED", ignoreCase = true) || text.contains("Rejected", ignoreCase = true) || text.contains("Cancelled", ignoreCase = true) || text.contains("Pending", ignoreCase = true)
    val isSuccess = text.contains("Approved", ignoreCase = true) || text.contains("Completed", ignoreCase = true) || text.contains("Verified", ignoreCase = true)
    val bg = if (isAlert) PumpkinOrange.copy(alpha = 0.2f) else if (isSuccess) Color(0xFF2E7D32).copy(alpha = 0.15f) else AccentBlue.copy(alpha = 0.2f)
    val txtCol = if (isAlert) PumpkinOrange else if (isSuccess) Color(0xFF2E7D32) else AccentBlue

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 11.sp,
            color = txtCol,
            fontWeight = FontWeight.Bold
        )
    }
}
