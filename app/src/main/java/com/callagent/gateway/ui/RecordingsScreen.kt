package com.callagent.gateway.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colors
private val Background = Color(0xFF0F172A)
private val BackgroundElevated = Color(0xFF1E293B)
private val Primary = Color(0xFF0EA5E9)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFFCBD5E1)
private val TextMuted = Color(0xFF94A3B8)
private val Success = Color(0xFF10B981)
private val Warning = Color(0xFFF59E0B)

data class Recording(
    val id: String,
    val contact: String,
    val date: Long,
    val duration: Long,
    val size: Long
)

@Composable
fun RecordingsScreen() {
    // Mock data for now
    val recordings by remember { mutableStateOf<List<Recording>>(emptyList()) }

    Box(modifier = Modifier.fillMaxSize().background(Background)) {
        if (recordings.isEmpty()) {
            // Empty state
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Primary.copy(alpha = 0.15f),
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Outlined.Folder, null, tint = Primary, modifier = Modifier.size(40.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text("No Recordings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Recorded calls will appear here", fontSize = 14.sp, color = TextMuted)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Info card
                Card(
                    modifier = Modifier.padding(horizontal = 32.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundElevated)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Info, null, tint = Warning, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Enable call recording in Settings to save conversations",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recordings.size, key = { recordings[it].id }) { index ->
                    RecordingItem(recording = recordings[index])
                }
            }
        }
    }
}

@Composable
fun RecordingItem(recording: Recording) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundElevated)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play button
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Success.copy(alpha = 0.15f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(Icons.Filled.PlayArrow, "Play", tint = Success, modifier = Modifier.size(24.dp))
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(recording.contact, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    formatRecordingInfo(recording),
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
            
            IconButton(onClick = { /* Delete */ }) {
                Icon(Icons.Outlined.Delete, "Delete", tint = TextMuted)
            }
        }
    }
}

fun formatRecordingInfo(rec: Recording): String {
    val sdf = java.text.SimpleDateFormat("MMM d, h:mm a", java.util.Locale.getDefault())
    val dateStr = sdf.format(java.util.Date(rec.date))
    val mb = rec.size / (1024 * 1024)
    return "$dateStr • ${rec.duration / 60}m • ${mb}MB"
}
