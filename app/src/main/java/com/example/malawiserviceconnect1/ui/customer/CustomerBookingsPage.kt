package com.example.malawiserviceconnect1.ui.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.BookingItem
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.ReviewItem
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun CustomerBookingsPage(
    bookings: List<BookingItem>,
    onOpenChat: (String, String) -> Unit,
    isDarkMode: Boolean
) {
    var reviewBookingTarget by remember { mutableStateOf<BookingItem?>(null) }
    var reviewStars by remember { mutableStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("My Bookings", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text("Manage active, pending, completed or cancelled appointments", fontSize = 12.sp, color = SoftIceBlue)
        }

        if (bookings.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text("No bookings found.", color = MutedText, fontSize = 14.sp)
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
                    Text("Provider: ${bk.providerName} • District: ${bk.district} • ${bk.price}", fontSize = 13.sp, color = MutedText)

                    if (bk.customerReviewed) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("★ Review Submitted", fontSize = 12.sp, color = PumpkinOrange, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (bk.status.equals("Accepted", ignoreCase = true) || bk.status.equals("Completed", ignoreCase = true)) {
                            Button(
                                onClick = {
                                    val currentUid = FirebaseRepository.currentUserProfile?.id.orEmpty()
                                    val currentName = FirebaseRepository.currentUserProfile?.name.orEmpty().ifEmpty { "Customer" }
                                    FirebaseRepository.startOrGetConversation(
                                        customerUid = currentUid,
                                        providerUid = bk.providerUid,
                                        customerName = currentName,
                                        providerName = bk.providerName,
                                        bookingId = bk.id
                                    ) { convId ->
                                        onOpenChat(convId, bk.providerName)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Chat", color = White, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (bk.status.equals("Pending", ignoreCase = true)) {
                            OutlinedButton(
                                onClick = {
                                    FirebaseRepository.updateBookingStatus(bk.id, "Cancelled") {}
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Cancel", color = Color.Red)
                            }
                        }

                        if (bk.status.equals("Completed", ignoreCase = true) && !bk.customerReviewed) {
                            Button(
                                onClick = { reviewBookingTarget = bk },
                                colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Review Service", color = White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    reviewBookingTarget?.let { bkTarget ->
        AlertDialog(
            onDismissRequest = { reviewBookingTarget = null },
            title = { Text("Review ${bkTarget.providerName}", color = DarkText, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Rate Quality of Service (1 - 5 Stars):", fontSize = 13.sp, color = DarkText)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { reviewStars = star }) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (star <= reviewStars) PumpkinOrange else Color.Gray
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        label = { Text("Your Review / Feedback", color = Color.DarkGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val currentUid = FirebaseRepository.currentUserProfile?.id.orEmpty()
                        val review = ReviewItem(
                            bookingId = bkTarget.id,
                            fromUid = currentUid,
                            toUid = bkTarget.providerUid,
                            rating = reviewStars,
                            comment = reviewComment.trim()
                        )
                        FirebaseRepository.addReview(review) { success ->
                            if (success) {
                                bkTarget.customerReviewed = true
                            }
                        }
                        reviewBookingTarget = null
                        reviewComment = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)
                ) {
                    Text("Submit Review", color = White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewBookingTarget = null }) {
                    Text("Cancel", color = Color.Red)
                }
            },
            containerColor = White
        )
    }
}
