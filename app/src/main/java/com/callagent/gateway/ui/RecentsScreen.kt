package com.callagent.gateway.ui

import android.Manifest
import android.content.pm.PackageManager
import android.provider.CallLog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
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
private val Error = Color(0xFFEF4444)
private val Border = Color(0xFF334155)

data class CallRecord(
    val id: String,
    val number: String,
    val name: String?,
    val date: Long,
    val duration: Long,
    val type: Int // 1=incoming, 2=outgoing, 3=missed
) {
    val typeIcon: androidx.compose.ui.graphics.vector.ImageVector
        get() = when (type) {
            1 -> Icons.Filled.CallReceived
            2 -> Icons.Filled.CallMade
            else -> Icons.Filled.CallMissed
        }
    
    val typeColor: Color
        get() = when (type) {
            1 -> Success  // Incoming - green
            2 -> Primary  // Outgoing - blue
            else -> Error // Missed - red
        }
    
    val typeLabel: String
        get() = when (type) {
            1 -> "Incoming"
            2 -> "Outgoing"
            else -> "Missed"
        }
}

@Composable
fun RecentsScreen(
    onCallClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var calls by remember { mutableStateOf<List<CallRecord>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var hasPermission by remember { mutableStateOf(false) }
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            isLoading = true
            calls = loadCallHistory(context)
            isLoading = false
        }
    }
    
    // Check and request permission on load
    LaunchedEffect(Unit) {
        hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
        
        if (hasPermission) {
            calls = loadCallHistory(context)
            isLoading = false
        } else {
            permissionLauncher.launch(Manifest.permission.READ_CALL_LOG)
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        if (!hasPermission) {
            // Permission request UI
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Primary.copy(alpha = 0.15f),
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(Icons.Outlined.History, null, tint = Primary, modifier = Modifier.size(40.dp))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Call History", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Grant permission to view your call history", fontSize = 14.sp, color = TextMuted)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.READ_CALL_LOG) },
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.LockOpen, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Grant Permission")
                    }
                }
            }
        } else if (isLoading) {
            // Loading state
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        } else if (calls.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.History, null, tint = TextMuted, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No recent calls", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Your call history will appear here", fontSize = 14.sp, color = TextMuted)
                }
            }
        } else {
            // Call list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(calls, key = { it.id }) { call ->
                    CallItem(
                        call = call,
                        onClick = { onCallClick(call.number) }
                    )
                }
            }
        }
    }
}

@Composable
fun CallItem(
    call: CallRecord,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundElevated)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Surface(
                shape = CircleShape,
                color = call.typeColor.copy(alpha = 0.15f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        call.typeIcon,
                        contentDescription = call.typeLabel,
                        tint = call.typeColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = call.name ?: formatPhoneNumber(call.number),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = call.typeLabel,
                        fontSize = 12.sp,
                        color = call.typeColor
                    )
                    if (call.duration > 0) {
                        Text(
                            text = " • ${formatRecentDuration(call.duration)}",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }
            }
            
            // Time
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRecentTime(call.date),
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Call button
            IconButton(onClick = onClick) {
                Icon(Icons.Filled.Call, "Call", tint = Primary)
            }
        }
    }
}

fun loadCallHistory(context: android.content.Context): List<CallRecord> {
    val calls = mutableListOf<CallRecord>()
    
    try {
        val cursor = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            arrayOf(
                CallLog.Calls._ID,
                CallLog.Calls.NUMBER,
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION,
                CallLog.Calls.TYPE
            ),
            null,
            null,
            "${CallLog.Calls.DATE} DESC"
        )
        
        cursor?.use {
            val idIndex = it.getColumnIndex(CallLog.Calls._ID)
            val numberIndex = it.getColumnIndex(CallLog.Calls.NUMBER)
            val nameIndex = it.getColumnIndex(CallLog.Calls.CACHED_NAME)
            val dateIndex = it.getColumnIndex(CallLog.Calls.DATE)
            val durationIndex = it.getColumnIndex(CallLog.Calls.DURATION)
            val typeIndex = it.getColumnIndex(CallLog.Calls.TYPE)
            
            while (it.moveToNext()) {
                calls.add(CallRecord(
                    id = it.getString(idIndex),
                    number = it.getString(numberIndex) ?: "",
                    name = it.getString(nameIndex),
                    date = it.getLong(dateIndex),
                    duration = it.getLong(durationIndex),
                    type = it.getInt(typeIndex)
                ))
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    
    return calls
}

fun formatRecentTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60000 -> "Just now"
        diff < 3600000 -> "${diff / 60000}m ago"
        diff < 86400000 -> "${diff / 3600000}h ago"
        diff < 604800000 -> "${diff / 86400000}d ago"
        else -> {
            val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}

fun formatPhoneNumber(number: String): String {
    if (number.isEmpty()) return "Unknown"
    // Simple formatting: +91 12345 67890 -> +91 12345 67890
    // Or US: (123) 456-7890
    return try {
        when {
            number.startsWith("+") && number.length > 5 -> 
                "${number.take(3)} ${number.drop(3).take(2)} ${number.drop(5).take(5)} ${number.drop(10)}"
            number.length == 10 -> 
                "(${number.take(3)}) ${number.drop(3).take(3)}-${number.drop(6)}"
            else -> number
        }.trim()
    } catch (e: Exception) {
        number
    }
}
