package com.example.malawiserviceconnect1.ui.admin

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
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.PendingVettingProvider
import com.example.malawiserviceconnect1.ui.customer.Badge
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun AdminVettingPage(
    vettingList: List<PendingVettingProvider>,
    isDarkMode: Boolean
) {
    var inspectTarget by remember { mutableStateOf<PendingVettingProvider?>(null) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    val adminName = FirebaseRepository.currentUserProfile?.name.orEmpty().ifEmpty { "Admin" }

    LaunchedEffect(Unit) {
        val uid = FirebaseRepository.currentUserProfile?.id.orEmpty()
        if (uid.isNotEmpty()) {
            FirebaseRepository.markFirstVisitCompleted(uid)
        }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    val isFirst = FirebaseRepository.currentUserProfile?.isFirstVisit ?: true
                    val greeting = if (isFirst) "Welcome" else "Welcome back"
                    Text("$greeting, $adminName!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("National Registry & Provider Certifications Vetting", fontSize = 12.sp, color = SoftIceBlue)
                }
            }
        }

        if (vettingList.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text("No pending provider applications for vetting.", color = MutedText, fontSize = 14.sp)
                    }
                }
            }
        }

        items(vettingList) { p ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(p.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                        Badge(p.status)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Trade: ${p.trade} • District: ${p.district}", fontSize = 13.sp, color = MutedText)

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { inspectTarget = p },
                        colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Inspect Certifications", color = White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                p.status = "Rejected"
                                val pUid = p.id.removePrefix("PV-")
                                FirebaseRepository.updateVettingStatus(p.id, pUid, "Rejected") {}
                                feedbackMessage = "Provider ${p.name} status updated to REJECTED (Denied)."
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Reject", color = Color.Red)
                        }
                        Button(
                            onClick = {
                                p.status = "Approved"
                                val pUid = p.id.removePrefix("PV-")
                                FirebaseRepository.updateVettingStatus(p.id, pUid, "Approved") {}
                                feedbackMessage = "Provider ${p.name} APPROVED successfully!"
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Approve", color = White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    inspectTarget?.let { pTarget ->
        AlertDialog(
            onDismissRequest = { inspectTarget = null },
            title = { Text("${pTarget.name} Certifications", color = DarkText, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• ${pTarget.tevetaCertId} [TEVETA Certified]", fontSize = 13.sp, color = DarkText)
                    Text("• ${pTarget.nationalId} [Malawi National ID Verified]", fontSize = 13.sp, color = DarkText)
                    Text("• Police Clearance Certificate [No Criminal Record]", fontSize = 13.sp, color = DarkText)
                }
            },
            confirmButton = {
                Button(onClick = { inspectTarget = null }, colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)) {
                    Text("Close Inspection", color = White, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = White
        )
    }

    feedbackMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { feedbackMessage = null },
            title = { Text("Admin Audit Confirmation", fontWeight = FontWeight.Bold, color = DarkText) },
            text = { Text(msg, fontSize = 14.sp, color = DarkText) },
            confirmButton = {
                Button(onClick = { feedbackMessage = null }, colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)) {
                    Text("OK", color = White, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = White
        )
    }
}
