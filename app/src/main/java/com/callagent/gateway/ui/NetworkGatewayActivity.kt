package com.callagent.gateway.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colors
private val Background = Color(0xFF0F172A)
private val BackgroundElevated = Color(0xFF1E293B)
private val Primary = Color(0xFF0EA5E9)
private val PrimaryLight = Color(0xFF38BDF8)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFFCBD5E1)
private val TextMuted = Color(0xFF94A3B8)
private val Success = Color(0xFF10B981)
private val Warning = Color(0xFFF59E0B)
private val Error = Color(0xFFEF4444)
private val Border = Color(0xFF334155)

class NetworkGatewayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NetworkGatewayScreen(
                onBack = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkGatewayScreen(onBack: () -> Unit = {}) {
    var connectionState by remember { mutableStateOf("disconnected") }
    var serverIp by remember { mutableStateOf(TextFieldValue("192.168.1.")) }
    var serverPort by remember { mutableStateOf(TextFieldValue("27183")) }
    
    val isConnecting = connectionState == "connecting"
    val isConnected = connectionState == "connected"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Header
        TopAppBar(
            title = {
                Column {
                    Text("Network Gateway", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        if (isConnected) "Connected" else "Offline",
                        fontSize = 12.sp,
                        color = if (isConnected) Success else TextMuted
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = TextPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundElevated)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status icon
            Surface(
                shape = RoundedCornerShape(50),
                color = when {
                    isConnected -> Success.copy(alpha = 0.15f)
                    isConnecting -> Warning.copy(alpha = 0.15f)
                    else -> Primary.copy(alpha = 0.1f)
                },
                modifier = Modifier.size(100.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        when {
                            isConnected -> Icons.Filled.Wifi
                            isConnecting -> Icons.Filled.Sync
                            else -> Icons.Outlined.Wifi
                        },
                        contentDescription = null,
                        tint = when {
                            isConnected -> Success
                            isConnecting -> Warning
                            else -> Primary
                        },
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                when {
                    isConnected -> "Network Connected"
                    isConnecting -> "Connecting..."
                    else -> "Connect over Network"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                when {
                    isConnected -> "Gateway is ready to receive calls"
                    isConnecting -> "Connecting to gateway..."
                    else -> "Enter your desktop's IP address"
                },
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Server settings card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundElevated)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Computer, null, tint = Primary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Gateway Server", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // IP
                    OutlinedTextField(
                        value = serverIp,
                        onValueChange = { serverIp = it },
                        label = { Text("Server IP", color = TextMuted) },
                        placeholder = { Text("e.g., 192.168.1.100", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Outlined.Router, null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = Border,
                            cursorColor = PrimaryLight
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Port
                    OutlinedTextField(
                        value = serverPort,
                        onValueChange = { serverPort = it },
                        label = { Text("Port", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Outlined.SettingsEthernet, null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = Border,
                            cursorColor = PrimaryLight
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Help text
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Find IP in Gateway Desktop app",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Connect button
            Button(
                onClick = {
                    connectionState = "connecting"
                    // Simulate connection
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isConnected) Error else Primary
                )
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(
                        if (isConnected) Icons.Filled.Close else Icons.Filled.Link,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isConnected) "Disconnect" else "Connect",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
