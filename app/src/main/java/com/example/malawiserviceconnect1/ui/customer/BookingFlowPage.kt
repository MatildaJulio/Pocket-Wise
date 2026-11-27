package com.example.malawiserviceconnect1.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.BookingItem
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingFlowPage(
    providerUid: String,
    serviceId: String,
    onBack: () -> Unit,
    onBookingConfirmed: () -> Unit,
    isDarkMode: Boolean
) {
    var locationNote by remember { mutableStateOf("") }
    var selectedTimeSlot by remember { mutableStateOf("09:00 - 11:00") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var providerName by remember { mutableStateOf("Service Provider") }
    var serviceName by remember { mutableStateOf("Trade Service") }
    var servicePrice by remember { mutableStateOf("MWK 5,000") }
    var providerDistrict by remember { mutableStateOf("Blantyre") }

    LaunchedEffect(providerUid, serviceId) {
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(providerUid).get().addOnSuccessListener { doc ->
            if (doc != null && doc.exists()) {
                providerName = doc.getString("name") ?: "Service Provider"
                providerDistrict = doc.getString("district") ?: "Blantyre"
            }
        }
        db.collection("services").document(serviceId).get().addOnSuccessListener { doc ->
            if (doc != null && doc.exists()) {
                serviceName = doc.getString("name") ?: "Trade Service"
                servicePrice = doc.getString("price") ?: "MWK 5,000"
            }
        }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    val timeSlots = listOf("09:00 - 11:00", "11:30 - 13:30", "14:00 - 16:00", "16:30 - 18:30")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Service", fontWeight = FontWeight.Bold, color = PumpkinOrange) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PumpkinOrange)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surface)
            )
        },
        bottomBar = {
            Surface(
                color = surface,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (errorMessage != null) {
                        Text(errorMessage ?: "", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Button(
                        onClick = {
                            if (locationNote.trim().isEmpty()) {
                                errorMessage = "Please enter service location / landmark."
                                return@Button
                            }
                            isSubmitting = true
                            errorMessage = null
                            val currentUid = FirebaseRepository.currentUserProfile?.id.orEmpty()
                            val currentName = FirebaseRepository.currentUserProfile?.name.orEmpty().ifEmpty { "Customer" }

                            val booking = BookingItem(
                                customerUid = currentUid,
                                customerName = currentName,
                                providerUid = providerUid,
                                providerName = providerName,
                                serviceId = serviceId,
                                serviceName = serviceName,
                                price = servicePrice,
                                district = providerDistrict,
                                locationNote = locationNote.trim(),
                                scheduledTime = selectedTimeSlot,
                                status = "Pending"
                            )
                            FirebaseRepository.addBooking(booking) { success ->
                                isSubmitting = false
                                if (success) {
                                    onBookingConfirmed()
                                } else {
                                    errorMessage = "Failed to save booking. Please check connection and try again."
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text("Confirm Booking Request", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = White)
                        }
                    }
                }
            }
        }
    ) { padding ->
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
                        Text("Booking Summary", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Provider: $providerName", fontSize = 14.sp, color = textColor)
                        Text("Service: $serviceName", fontSize = 14.sp, color = textColor)
                        Text("Price: $servicePrice", fontSize = 14.sp, color = PumpkinOrange, fontWeight = FontWeight.Bold)
                        Text("District: $providerDistrict", fontSize = 13.sp, color = MutedText)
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
                        Text("Select Time Slot", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                        Spacer(modifier = Modifier.height(12.dp))

                        timeSlots.chunked(2).forEach { rowSlots ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowSlots.forEach { slot ->
                                    val isSelected = selectedTimeSlot == slot
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(45.dp)
                                            .clickable { selectedTimeSlot = slot },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) PumpkinOrange else NavyDark,
                                        border = BorderStroke(1.dp, PumpkinOrange)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(slot, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = White)
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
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
                        Text("Service Location Note / Landmark (*Required)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = locationNote,
                            onValueChange = { locationNote = it },
                            placeholder = { Text("e.g. Area 3, near Shoprite", color = Color.Gray) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = White, unfocusedContainerColor = White,
                                focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                                focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                            )
                        )
                    }
                }
            }
        }
    }
}
