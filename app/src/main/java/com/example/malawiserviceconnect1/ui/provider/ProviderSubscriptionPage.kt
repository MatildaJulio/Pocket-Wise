package com.example.malawiserviceconnect1.ui.provider

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.ui.customer.Badge
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun ProviderSubscriptionPage(isDarkMode: Boolean) {
    var subRenewed by remember { mutableStateOf(false) }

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
                    Badge("Active Subscription")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Provider Monthly Plan", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = textColor)
                    Text("MWK 3,000 / month", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AccentBlue)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Allows listing services, receiving customer leads, and calendar sync across Malawi.", fontSize = 12.sp, color = MutedText)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Renewal Date: 1 November 2026\nPayment Method: Airtel Money / Mpamba (099****342)", fontSize = 13.sp, color = textColor)

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { subRenewed = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Renew / Manage Subscription", fontWeight = FontWeight.Bold, color = NavyDeep)
                    }

                    if (subRenewed) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Subscription renewed successfully until 1 December 2026!", color = AccentBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
