package com.callagent.gateway.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.concurrent.TimeUnit

// Colors
private val Bg = Color(0xFF0F172A)
private val BgElevated = Color(0xFF1E293B)
private val Primary = Color(0xFF0EA5E9)
private val TextPri = Color(0xFFF1F5F9)
private val TextSec = Color(0xFFCBD5E1)
private val TextMut = Color(0xFF94A3B8)
private val Success = Color(0xFF10B981)
private val Error = Color(0xFFEF4444)

class CallScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        val number = intent.getStringExtra("number") ?: "Unknown"
        val name = intent.getStringExtra("name")
        
        setContent {
            CallScreen(
                contactName = name ?: number,
                contactNumber = number,
                onEndCall = { finish() }
            )
        }
    }
}

@Composable
fun CallScreen(
    contactName: String = "Unknown",
    contactNumber: String = "",
    onEndCall: () -> Unit = {}
) {
    var callState by remember { mutableStateOf("connecting") }
    var callDuration by remember { mutableStateOf(0L) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(false) }
    var showKeypad by remember { mutableStateOf(false) }
    
    // Simulate call connecting
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        callState = "connected"
    }
    
    // Timer for call duration
    LaunchedEffect(callState) {
        if (callState == "connected") {
            while (true) {
                kotlinx.coroutines.delay(1000)
                callDuration++
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(80.dp))
        
        // Animated pulse for connecting state
        if (callState == "connecting") {
            val infiniteTransition = rememberInfiniteTransition()
            val scale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 0.7f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = Primary.copy(alpha = alpha),
                    modifier = Modifier
                        .size(120.dp)
                        .scale(scale)
                ) {}
                Surface(
                    shape = CircleShape,
                    color = BgElevated,
                    modifier = Modifier.size(100.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(contactName.firstOrNull()?.uppercase() ?: "?", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = TextPri)
                    }
                }
            }
        } else {
            // Connected - static avatar
            Surface(
                shape = CircleShape,
                color = Success.copy(alpha = 0.15f),
                modifier = Modifier.size(100.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(contactName.firstOrNull()?.uppercase() ?: "?", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Success)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Contact name
        Text(
            contactName,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPri
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Call state / duration
        Text(
            when (callState) {
                "connecting" -> "Calling..."
                "connected" -> formatCallDuration(callDuration)
                else -> "Ended"
            },
            fontSize = 18.sp,
            color = if (callState == "connected") Success else TextMut
        )
        
        if (contactNumber.isNotEmpty() && contactNumber != contactName) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(contactNumber, fontSize = 14.sp, color = TextMut)
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Call controls
        Column(
            modifier = Modifier.padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top row: Mute, Keypad, Speaker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CallControlButton(
                    icon = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    label = if (isMuted) "Unmute" else "Mute",
                    active = isMuted,
                    onClick = { isMuted = !isMuted }
                )
                
                CallControlButton(
                    icon = Icons.Filled.Dialpad,
                    label = "Keypad",
                    active = showKeypad,
                    onClick = { showKeypad = !showKeypad }
                )
                
                CallControlButton(
                    icon = if (isSpeakerOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    label = "Speaker",
                    active = isSpeakerOn,
                    onClick = { isSpeakerOn = !isSpeakerOn }
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Keypad (if shown)
            if (showKeypad) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BgElevated)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val keypadKeys = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("*", "0", "#")
                        )
                        keypadKeys.forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                row.forEach { key ->
                                    TextButton(
                                        onClick = { /* Play DTMF tone */ },
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Text(key, fontSize = 28.sp, fontWeight = FontWeight.Medium, color = TextPri)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // End call button
            FilledIconButton(
                onClick = onEndCall,
                modifier = Modifier.size(72.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Error),
                shape = CircleShape
            ) {
                Icon(Icons.Filled.CallEnd, "End Call", modifier = Modifier.size(32.dp), tint = Color.White)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("End call", fontSize = 12.sp, color = TextMut)
        }
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun CallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(56.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = if (active) Primary else BgElevated
            ),
            shape = CircleShape
        ) {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(24.dp),
                tint = if (active) Color.White else TextSec
            )
        }
        Text(label, fontSize = 12.sp, color = TextMut)
    }
}

fun formatCallDuration(seconds: Long): String {
    val mins = java.util.concurrent.TimeUnit.SECONDS.toMinutes(seconds)
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}
