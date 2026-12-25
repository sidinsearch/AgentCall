package com.callagent.gateway.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callagent.gateway.ui.theme.*

class ShizukuSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AgentCallTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    ShizukuTutorialScreen(
                        onBackClick = { finish() },
                        onInstallShizukuClick = { openPlayStoreShizuku() },
                        onOpenShizukuClick = { openShizukuApp() }
                    )
                }
            }
        }
    }
    
    private fun openPlayStoreShizuku() {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("market://details?id=moe.shizuku.privileged.api")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }
    }
    
    private fun openShizukuApp() {
        try {
            val intent = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        } catch (e: Exception) {
            openPlayStoreShizuku()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShizukuTutorialScreen(
    onBackClick: () -> Unit,
    onInstallShizukuClick: () -> Unit,
    onOpenShizukuClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = { Text("Setup Shizuku") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Background,
                titleContentColor = TextPrimary
            )
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                "Enable Call Recording Without Root",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            
            Text(
                "Shizuku lets AgentCall record calls without rooting your phone. Follow these steps:",
                fontSize = 14.sp,
                color = TextSecondary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Step 1
            TutorialStep(
                number = 1,
                title = "Install Shizuku",
                description = "Download Shizuku from Play Store or GitHub.",
                buttonText = "Install Shizuku",
                onClick = onInstallShizukuClick,
                icon = Icons.Filled.Download
            )
            
            // Step 2
            TutorialStep(
                number = 2,
                title = "Enable Wireless Debugging",
                description = "Go to Settings > Developer Options > Wireless Debugging. Turn it ON.",
                details = listOf(
                    "If Developer Options is hidden, go to Settings > About Phone and tap Build Number 7 times",
                    "Android 11+ supports wireless debugging",
                    "For Android 8-10, use USB debugging instead"
                ),
                icon = Icons.Filled.Settings
            )
            
            // Step 3
            TutorialStep(
                number = 3,
                title = "Start Shizuku Service",
                description = "Open Shizuku app and tap Start.",
                details = listOf(
                    "For wireless debugging: Tap Pair, then enter pairing code from Settings",
                    "For USB debugging: Connect to PC and run adb tcpip 5555, then use that option in Shizuku",
                    "Shizuku should show Active status"
                ),
                buttonText = "Open Shizuku",
                onClick = onOpenShizukuClick,
                icon = Icons.Filled.PlayArrow
            )
            
            // Step 4
            TutorialStep(
                number = 4,
                title = "Authorize AgentCall",
                description = "Return to AgentCall and allow Shizuku permission when prompted.",
                details = listOf(
                    "Shizuku will show a permission dialog",
                    "Grant permission to let AgentCall record calls",
                    "You only need to do this once"
                ),
                icon = Icons.Filled.Check
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Info card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = BackgroundElevated
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Shizuku uses Android's built-in permissions system. Your data stays on your device.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun TutorialStep(
    number: Int,
    title: String,
    description: String,
    details: List<String> = emptyList(),
    buttonText: String? = null,
    onClick: (() -> Unit)? = null,
    icon: ImageVector
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = BackgroundElevated
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x3314B8A6), // Primary with 20% opacity
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        "Step $number",
                        fontSize = 11.sp,
                        color = Primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                description,
                fontSize = 14.sp,
                color = TextSecondary
            )
            
            if (details.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                details.forEach { detail ->
                    Row(
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            "•",
                            fontSize = 13.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            detail,
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                    }
                }
            }
            
            if (buttonText != null && onClick != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(buttonText, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
