package com.callagent.gateway.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colors
private val Background = Color(0xFF0F172A)
private val BackgroundElevated = Color(0xFF1E293B)
private val Primary = Color(0xFF0EA5E9)
private val PrimaryLight = Color(0xFF38BDF8)
private val TextPrimarymary = Color(0xFFF1F5F9)
private val TextSecondaryondary = Color(0xFFCBD5E1)
private val TextMuteded = Color(0xFF94A3B8)
private val Success = Color(0xFF10B981)
private val Warning = Color(0xFFF59E0B)
private val Error = Color(0xFFEF4444)
private val Border = Color(0xFF334155)

class GatewayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GatewaySelectScreen(
                onUsbClick = { 
                    startActivity(android.content.Intent(this, UsbGatewayActivity::class.java))
                },
                onNetworkClick = {
                    startActivity(android.content.Intent(this, NetworkGatewayActivity::class.java))
                },
                onBack = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GatewaySelectScreen(
    onUsbClick: () -> Unit = {},
    onNetworkClick: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Header
        TopAppBar(
            title = {
                Text(
                    "Connect to Desktop",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = TextPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundElevated)
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Description
            Text(
                "Choose how to connect to your desktop AgentCall gateway",
                fontSize = 16.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // USB Option
            GatewayOptionCard(
                icon = Icons.Filled.Usb,
                title = "USB Connection",
                subtitle = "Wired, faster, reliable",
                description = "Connect via USB cable for lowest latency. Best for stable calls.",
                status = "Recommended",
                statusColor = Success,
                onClick = onUsbClick
            )

            // Network Option
            GatewayOptionCard(
                icon = Icons.Filled.Wifi,
                title = "Network Connection",
                subtitle = "Wireless, anywhere",
                description = "Connect over local network. Works across room without cables.",
                status = null,
                statusColor = Primary,
                onClick = onNetworkClick
            )

            Spacer(modifier = Modifier.weight(1f))

            // Help text
            Text(
                "Both require AgentCall Desktop running on your computer",
                fontSize = 13.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun GatewayOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    description: String,
    status: String?,
    statusColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundElevated)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Primary.copy(alpha = 0.15f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(icon, null, tint = Primary, modifier = Modifier.size(28.dp))
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        if (status != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = statusColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    status,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = statusColor
                                )
                            }
                        }
                    }
                    Text(
                        subtitle,
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                }

                Icon(
                    Icons.Filled.ChevronRight,
                    null,
                    tint = TextMuted,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                description,
                fontSize = 14.sp,
                color = TextSecondary,
                lineHeight = 20.sp
            )
        }
    }
}
