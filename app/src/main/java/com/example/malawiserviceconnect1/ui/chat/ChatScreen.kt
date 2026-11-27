package com.example.malawiserviceconnect1.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.ChatMessage
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    conversationId: String,
    otherParticipantName: String,
    onBack: () -> Unit,
    isDarkMode: Boolean = false
) {
    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    val currentUid = FirebaseRepository.currentUserProfile?.id.orEmpty()
    val currentName = FirebaseRepository.currentUserProfile?.name.orEmpty().ifEmpty { "User" }
    var isSending by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    DisposableEffect(conversationId) {
        val registration = FirebaseRepository.listenToMessages(conversationId) { updatedList ->
            messages.clear()
            messages.addAll(updatedList)
        }
        onDispose { registration.remove() }
    }

    val surface = if (isDarkMode) NavyDark else White
    val bg = if (isDarkMode) NavyDeep else SoftIceBlue
    val textColor = if (isDarkMode) White else DarkText

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(otherParticipantName, fontWeight = FontWeight.Bold, color = if (isDarkMode) AccentBlue else NavyDark) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = if (isDarkMode) AccentBlue else NavyDark)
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Type a message...", color = Color.Gray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val textToSend = messageText.trim()
                            if (textToSend.isNotEmpty() && !isSending) {
                                isSending = true
                                messageText = ""
                                FirebaseRepository.sendMessage(
                                    conversationId = conversationId,
                                    senderUid = currentUid,
                                    senderName = currentName,
                                    text = textToSend
                                ) {
                                    isSending = false
                                }
                            }
                        },
                        enabled = messageText.trim().isNotEmpty() && !isSending
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = AccentBlue)
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(bg)
        ) {
            if (messages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No messages yet. Send a message to start chatting!", color = MutedText, fontSize = 14.sp)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { msg ->
                        val isMe = msg.senderUid == currentUid || msg.senderName.equals(currentName, ignoreCase = true)
                        ChatBubble(message = msg, isMe = isMe, isDarkMode = isDarkMode)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, isMe: Boolean, isDarkMode: Boolean) {
    val bubbleColor = if (isMe) AccentBlue else if (isDarkMode) NavyDark else White
    val textCol = if (isMe) NavyDeep else if (isDarkMode) White else DarkText
    val align = if (isMe) Alignment.End else Alignment.Start

    val timeStr = remember(message.timestamp) {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        sdf.format(Date(message.timestamp))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 12.dp, topEnd = 12.dp,
                bottomStart = if (isMe) 12.dp else 2.dp,
                bottomEnd = if (isMe) 2.dp else 12.dp
            ),
            color = bubbleColor,
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!isMe) {
                    Text(message.senderName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentBlue)
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(message.text, fontSize = 14.sp, color = textCol)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timeStr,
                    fontSize = 9.sp,
                    color = textCol.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
