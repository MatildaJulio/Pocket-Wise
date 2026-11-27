package com.example.malawiserviceconnect1.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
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
import com.example.malawiserviceconnect1.data.malawiDistricts
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun CustomerSearchPage(
    onNavigateToProviderProfile: (String) -> Unit,
    onNavigateToBooking: (String) -> Unit,
    isDarkMode: Boolean
) {
    var query by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("Blantyre") }
    var districtExpanded by remember { mutableStateOf(false) }

    val providersList = remember { mutableStateListOf<AdminUserAccount>() }

    DisposableEffect(Unit) {
        val registration = FirebaseRepository.listenToUserAccounts { allUsers ->
            providersList.clear()
            providersList.addAll(allUsers.filter { it.role.contains("PROVIDER", ignoreCase = true) || it.role.contains("SERVICE", ignoreCase = true) })
        }
        onDispose { registration.remove() }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    val filteredProviders = providersList.filter { p ->
        val matchesQuery = query.trim().isEmpty() || p.name.contains(query, ignoreCase = true) || p.district.contains(query, ignoreCase = true)
        val matchesDistrict = selectedDistrict.isEmpty() || p.district.equals(selectedDistrict, ignoreCase = true)
        matchesQuery && matchesDistrict
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search service, trade or provider", color = Color.DarkGray) },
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
        }

        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedDistrict,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Search District", color = Color.DarkGray) },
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
        }

        item {
            Text("Available Service Providers in $selectedDistrict", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textColor)
        }

        if (filteredProviders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text("No registered service providers found matching your search. All registered providers will appear here in real time.", color = MutedText, fontSize = 14.sp)
                    }
                }
            }
        }

        items(filteredProviders) { p ->
            ProviderResultCard(
                name = p.name,
                trade = "Certified Professional",
                rating = "4.9 (Verified)",
                location = "District: ${p.district.ifEmpty { "Blantyre" }}",
                specialty = "Professional trade and technical services in ${p.district.ifEmpty { "Malawi" }}",
                onViewProfile = { onNavigateToProviderProfile(p.name) },
                onBookNow = { onNavigateToBooking(p.name) },
                surfaceColor = surface,
                textColor = textColor
            )
        }
    }
}

@Composable
fun ProviderResultCard(
    name: String,
    trade: String,
    rating: String,
    location: String,
    specialty: String,
    onViewProfile: () -> Unit,
    onBookNow: () -> Unit,
    surfaceColor: Color,
    textColor: Color
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentBlue,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(name.take(2).uppercase(), color = NavyDeep, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.Verified, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
                        }
                        Text(trade, fontSize = 12.sp, color = AccentBlue, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                            Text(" $rating • $location", fontSize = 12.sp, color = MutedText)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(specialty, fontSize = 12.sp, color = textColor)

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onViewProfile,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("View Profile", color = textColor)
                }
                Button(
                    onClick = onBookNow,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Book", color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
