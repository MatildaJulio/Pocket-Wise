package com.example.malawiserviceconnect1.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.AppRole
import com.example.malawiserviceconnect1.data.Conversation
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConversationListPage(
    onOpenConversation: (conversationId: String, otherParticipantName: String) -> Unit,
    isDarkMode: Boolean = false
) {
    val conversations = remember { mutableStateListOf<Conversation>() }
    val currentProfile = FirebaseRepository.currentUserProfile

    DisposableEffect(Unit) {
        val registration = FirebaseRepository.listenToUserConversations { updatedList ->
            conversations.clear()
            conversations.addAll(updatedList)
        }
        onDispose { registration.remove() }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Messages", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text("Direct communication regarding trade bookings and inquiries", fontSize = 12.sp, color = MutedText)
        }

        if (conversations.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text("No active conversations yet.", color = MutedText, fontSize = 14.sp)
                    }
                }
            }
        }

        items(conversations) { conv ->
            val otherName = if (currentProfile?.role == AppRole.SERVICE_PROVIDER) conv.customerName else conv.providerName

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenConversation(conv.id, otherName) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentBlue,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(otherName.take(2).uppercase(), color = NavyDeep, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(otherName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textColor)
                            val timeStr = remember(conv.lastMessageTimestamp) {
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(conv.lastMessageTimestamp))
                            }
                            Text(timeStr, fontSize = 10.sp, color = MutedText)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(conv.lastMessage, fontSize = 12.sp, color = MutedText, maxLines = 1)
                    }
                }
            }
        }
    }
}
