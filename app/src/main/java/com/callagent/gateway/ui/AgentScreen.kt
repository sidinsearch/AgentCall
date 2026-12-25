package com.callagent.gateway.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

// Colors
private val Background = Color(0xFF0F172A)
private val BackgroundElevated = Color(0xFF1E293B)
private val Primary = Color(0xFF0EA5E9)
private val PrimaryLight = Color(0xFF38BDF8)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFFCBD5E1)
private val TextMuted = Color(0xFF94A3B8)
private val Success = Color(0xFF10B981)
private val Border = Color(0xFF334155)

data class ChatMsg(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val fromUser: Boolean,
    val time: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentScreen(
    onSettingsClick: () -> Unit = {}
) {
    var messages by remember { mutableStateOf(listOf<ChatMsg>()) }
    var input by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }
    var isCallActive by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    
    // Welcome message
    LaunchedEffect(Unit) {
        if (messages.isEmpty()) {
            messages = listOf(ChatMsg(
                text = "Hi! I'm AgentCall, your AI voice assistant. How can I help you today?",
                fromUser = false
            ))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = BackgroundElevated
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status indicator
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            if (isCallActive) Success else TextMuted,
                            RoundedCornerShape(50)
                        )
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "AI Assistant",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        if (isCallActive) "Call active" else "Ready to help",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
                
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Outlined.Settings, "Settings", tint = TextSecondary)
                }
                
                // Call button
                Button(
                    onClick = { isCallActive = !isCallActive },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCallActive) Success else Primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(
                        if (isCallActive) Icons.Filled.CallEnd else Icons.Filled.Call,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isCallActive) "End" else "Call")
                }
            }
        }
        
        // Call mode controls
        if (isCallActive) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = BackgroundElevated.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CallBtn(
                        icon = if (isListening) Icons.Filled.Mic else Icons.Filled.MicOff,
                        label = if (isListening) "Mute" else "Unmute",
                        active = isListening,
                        onClick = { isListening = !isListening }
                    )
                    
                    CallBtn(
                        icon = Icons.Filled.SwitchAccount,
                        label = "Take Over",
                        active = false,
                        onClick = { /* TODO */ }
                    )
                    
                    CallBtn(
                        icon = Icons.Filled.CallEnd,
                        label = "End AI",
                        active = false,
                        color = Color(0xFFEF4444),
                        onClick = { isCallActive = false }
                    )
                }
            }
        }
        
        // Messages
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                MessageBubble(msg)
            }
            
            if (isTyping) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BackgroundElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI is typing...", fontSize = 14.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
        
        // Empty state
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.Chat,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Start a conversation", fontSize = 18.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Ask anything or start a voice call", fontSize = 14.sp, color = TextMuted)
                }
            }
        }
        
        // Input
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = BackgroundElevated
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Type a message...", color = TextMuted) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Border,
                        cursorColor = PrimaryLight
                    ),
                    maxLines = 4
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                FilledIconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            messages = messages + ChatMsg(text = input, fromUser = true)
                            input = ""
                            isTyping = true
                        }
                    },
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Primary
                    ),
                    enabled = input.isNotBlank()
                ) {
                    Icon(Icons.Filled.Send, "Send", tint = Color.White)
                }
            }
        }
    }
    
    // Simulate AI response
    LaunchedEffect(isTyping) {
        if (isTyping) {
            kotlinx.coroutines.delay(1500)
            messages = messages + ChatMsg(
                text = listOf(
                    "I understand. Let me help you with that.",
                    "Sure! What would you like to know?",
                    "I'm here to assist. Go ahead.",
                    "Got it! Is there anything specific you need?"
                ).random(),
                fromUser = false
            )
            isTyping = false
        }
    }
}

@Composable
fun MessageBubble(msg: ChatMsg) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (msg.fromUser) 16.dp else 4.dp,
                bottomEnd = if (msg.fromUser) 4.dp else 16.dp
            ),
            color = if (msg.fromUser) Primary else BackgroundElevated,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    msg.text,
                    fontSize = 15.sp,
                    color = if (msg.fromUser) Color.White else TextPrimary,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    formatCallTime(msg.time),
                    fontSize = 11.sp,
                    color = if (msg.fromUser) Color.White.copy(alpha = 0.7f) else TextMuted
                )
            }
        }
    }
}

@Composable
fun CallBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    color: Color = Primary,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(56.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = color.copy(alpha = 0.15f)
            )
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        }
        Text(label, fontSize = 12.sp, color = color)
    }
}

fun formatCallTime(ts: Long): String {
    val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(ts))
}
