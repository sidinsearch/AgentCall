package com.callagent.gateway.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colors (inline)
private val Background = Color(0xFF0F172A)
private val BackgroundElevated = Color(0xFF1E293B)
private val Primary = Color(0xFF0EA5E9)
private val PrimaryLight = Color(0xFF38BDF8)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFFCBD5E1)
private val TextMuted = Color(0xFF94A3B8)
private val Success = Color(0xFF10B981)
private val Warning = Color(0xFFF59E0B)
private val Info = Color(0xFF3B82F6)
private val Error = Color(0xFFEF4444)
private val TabActive = Primary
private val Border = Color(0xFF334155)

/**
 * Modern Dialer Screen with Linear-inspired dark UI
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialerScreen(
    onCallButtonClick: (String) -> Unit = {},
    onGatewayClick: () -> Unit = {},
    onShizukuSetupClick: () -> Unit = {},
    statusText: String = "Ready to call",
    shizukuState: ShizukuState = ShizukuState.NotInstalled
) {
    var selectedTab by remember { mutableStateOf(DialerTab.DIALPAD) }
    var dialNumber by remember { mutableStateOf(TextFieldValue("")) }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "AgentCall",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        ShizukuStatusIndicator(state = shizukuState, onClick = onShizukuSetupClick)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundElevated,
                    titleContentColor = TextPrimary
                ),
                actions = {
                    Surface(
                        onClick = onGatewayClick,
                        shape = RoundedCornerShape(16.dp),
                        color = Primary.copy(alpha = 0.15f),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.Settings,
                                contentDescription = "Gateway",
                                tint = Primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Gateway",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = BackgroundElevated,
                contentColor = TextSecondary
            ) {
                NavigationBarItem(
                    selected = selectedTab == DialerTab.RECENTS,
                    onClick = { selectedTab = DialerTab.RECENTS },
                    icon = { Icon(Icons.Outlined.History, "Recents") },
                    label = { Text("Recents") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TabActive,
                        indicatorColor = TabActive.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == DialerTab.CONTACTS,
                    onClick = { selectedTab = DialerTab.CONTACTS },
                    icon = { Icon(Icons.Outlined.Person, "Contacts") },
                    label = { Text("Contacts") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TabActive,
                        indicatorColor = TabActive.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == DialerTab.DIALPAD,
                    onClick = { selectedTab = DialerTab.DIALPAD },
                    icon = { Icon(Icons.Outlined.Dialpad, "Keypad") },
                    label = { Text("Keypad") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TabActive,
                        indicatorColor = TabActive.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == DialerTab.AGENT,
                    onClick = { selectedTab = DialerTab.AGENT },
                    icon = { Icon(Icons.Outlined.SmartToy, "Agent") },
                    label = { Text("Agent") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TabActive,
                        indicatorColor = TabActive.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == DialerTab.RECORDINGS,
                    onClick = { selectedTab = DialerTab.RECORDINGS },
                    icon = { Icon(Icons.Outlined.Folder, "Recordings") },
                    label = { Text("Recordings") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TabActive,
                        indicatorColor = TabActive.copy(alpha = 0.2f)
                    )
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
        ) {
            // Status banner
            StatusBanner(text = statusText)

            when (selectedTab) {
                DialerTab.RECENTS -> RecentsScreen()
                DialerTab.CONTACTS -> ContactsScreen()
                DialerTab.DIALPAD -> {
                    DialpadScreen(
                        number = dialNumber,
                        onNumberChange = { newValue -> dialNumber = newValue },
                        onCallClick = { onCallButtonClick(dialNumber.text) }
                    )
                }
                DialerTab.AGENT -> AgentScreen()
                DialerTab.RECORDINGS -> RecordingsScreen()
            }
        }
    }
}

enum class DialerTab {
    RECENTS, CONTACTS, DIALPAD, AGENT, RECORDINGS
}

sealed class ShizukuState {
    object NotInstalled : ShizukuState()
    object NotRunning : ShizukuState()
    object NotAuthorized : ShizukuState()
    object Connecting : ShizukuState()
    object Ready : ShizukuState()
    data class Error(val message: String) : ShizukuState()
}

@Composable
fun ShizukuStatusIndicator(state: ShizukuState, onClick: () -> Unit = {}) {
    val (color, text) = when (state) {
        is ShizukuState.NotInstalled -> Primary to "Setup"
        is ShizukuState.NotRunning -> Warning to "Start"
        is ShizukuState.NotAuthorized -> Warning to "Authorize"
        is ShizukuState.Connecting -> Info to "..."
        is ShizukuState.Ready -> Success to "Ready"
        is ShizukuState.Error -> Error to "Error"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.15f),
        modifier = Modifier.height(28.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = color
            )
        }
    }
}

@Composable
fun StatusBanner(text: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = BackgroundElevated
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Info,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                fontSize = 14.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun DialpadScreen(
    number: TextFieldValue,
    onNumberChange: (TextFieldValue) -> Unit,
    onCallClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Number display
        OutlinedTextField(
            value = number,
            onValueChange = onNumberChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            ),
            placeholder = {
                Text(
                    "Enter number",
                    color = TextMuted,
                    fontSize = 24.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        // Keypad grid with proper spacing
        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("*", "0", "#")
        )

        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                row.forEach { key ->
                    DialKey(
                        key = key,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onNumberChange(TextFieldValue(number.text + key))
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Backspace
            FilledTonalButton(
                onClick = {
                    if (number.text.isNotEmpty()) {
                        onNumberChange(TextFieldValue(
                            text = number.text.dropLast(1)
                        ))
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = KeyBackground
                )
            ) {
                Icon(
                    Icons.Outlined.Backspace,
                    contentDescription = "Delete",
                    tint = TextPrimary
                )
            }

            // Call button
            Button(
                onClick = onCallClick,
                modifier = Modifier
                    .weight(2f)
                    .height(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CallActive
                )
            ) {
                Icon(
                    Icons.Filled.Call,
                    contentDescription = "Call"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Call", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DialKey(
    key: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(76.dp)
            .padding(horizontal = 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (isPressed) KeyPressed else KeyBackground,
        tonalElevation = 0.dp
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = key,
                fontSize = 32.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun RecentsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Outlined.History,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = TextMuted
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No recent calls",
                fontSize = 18.sp,
                color = TextSecondary
            )
            Text(
                "Your call history will appear here",
                fontSize = 14.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
fun RecordingsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Outlined.Folder,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = TextMuted
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No recordings",
                fontSize = 18.sp,
                color = TextSecondary
            )
            Text(
                "Recorded calls will appear here",
                fontSize = 14.sp,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Setup Shizuku for call recording",
                fontSize = 12.sp,
                color = Primary
            )
        }
    }
}
