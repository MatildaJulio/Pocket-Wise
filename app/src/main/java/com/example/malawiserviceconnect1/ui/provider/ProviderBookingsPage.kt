package com.example.malawiserviceconnect1.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun ProviderBookingsPage(
    bookings: List<BookingItem>,
    onOpenChat: (String, String) -> Unit,
    isDarkMode: Boolean
) {
    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDarkMode) NavyDeep else SoftIceBlue)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Provider Bookings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text("Manage active, pending, accepted, completed and cancelled jobs", fontSize = 12.sp, color = SoftIceBlue)
        }

        if (bookings.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text("No job bookings found.", color = MutedText, fontSize = 14.sp)
                    }
                }
            }
        }

        items(bookings) { bk ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(bk.serviceName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                        Badge(bk.status)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Customer: ${bk.customerName} • District: ${bk.district}", fontSize = 13.sp, color = MutedText)
                    Text("Location: ${bk.locationNote} • Time: ${bk.scheduledTime}", fontSize = 12.sp, color = MutedText)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Agreed Rate: ${bk.price}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PumpkinOrange)

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (bk.status.equals("Pending", ignoreCase = true)) {
                            Button(
                                onClick = {
                                    FirebaseRepository.updateBookingStatus(bk.id, "Accepted") {}
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Accept", color = White, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    FirebaseRepository.updateBookingStatus(bk.id, "Declined") {}
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Decline", color = Color.Red)
                            }
                        } else if (bk.status.equals("Accepted", ignoreCase = true)) {
                            Button(
                                onClick = {
                                    FirebaseRepository.startOrGetConversation(
                                        customerUid = bk.customerUid,
                                        providerUid = bk.providerUid,
                                        customerName = bk.customerName,
                                        providerName = bk.providerName,
                                        bookingId = bk.id
                                    ) { convId ->
                                        onOpenChat(convId, bk.customerName)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Chat", color = White, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    FirebaseRepository.updateBookingStatus(bk.id, "Completed") {}
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Complete", color = White, fontWeight = FontWeight.Bold)
                            }
                        } else if (bk.status.equals("Completed", ignoreCase = true)) {
                            Text("Job Completed Successfully", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
