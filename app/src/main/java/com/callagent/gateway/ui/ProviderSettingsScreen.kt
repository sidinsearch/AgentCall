package com.callagent.gateway.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callagent.gateway.preferences.ProviderPreferences

// Colors
private val Bg = Color(0xFF0F172A)
private val BgElevated = Color(0xFF1E293B)
private val Primary = Color(0xFF0EA5E9)
private val PrimaryLight = Color(0xFF38BDF8)
private val TextPri = Color(0xFFF1F5F9)
private val TextSec = Color(0xFFCBD5E1)
private val TextMut = Color(0xFF94A3B8)
private val Border = Color(0xFF334155)
private val Success = Color(0xFF10B981)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderSettingsScreen(
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    // State for all settings
    var mode by remember { mutableStateOf("standalone") }
    var sttProvider by remember { mutableStateOf("sarvam") }
    var sttApiKey by remember { mutableStateOf("") }
    var sttLanguage by remember { mutableStateOf("en-IN") }
    var ttsProvider by remember { mutableStateOf("elevenlabs") }
    var ttsApiKey by remember { mutableStateOf("") }
    var ttsVoice by remember { mutableStateOf("rachel") }
    var llmProvider by remember { mutableStateOf("openai") }
    var llmApiKey by remember { mutableStateOf("") }
    var llmModel by remember { mutableStateOf("gpt-4o") }
    var receptionMsg by remember { mutableStateOf("Hi, this is the AI assistant. How can I help you today?") }
    
    val scrollState = rememberScrollState()
    var showSttKey by remember { mutableStateOf(false) }
    var showTtsKey by remember { mutableStateOf(false) }
    var showLlmKey by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
    ) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = BgElevated
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = TextPri)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "AI Provider Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPri
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode Selection
            SettingsCard("Connection Mode", Icons.Outlined.Hub) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModeCard(
                        title = "Standalone",
                        subtitle = "AI in app",
                        selected = mode == "standalone",
                        onClick = { mode = "standalone" },
                        modifier = Modifier.weight(1f)
                    )
                    ModeCard(
                        title = "Gateway",
                        subtitle = "External agents",
                        selected = mode == "gateway",
                        onClick = { mode = "gateway" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // STT Provider
            SettingsCard("Speech-to-Text", Icons.Outlined.Mic) {
                ProviderSpinner(
                    label = "Provider",
                    value = sttProvider,
                    options = ProviderPreferences.STT_PROVIDERS,
                    labels = ProviderPreferences.PROVIDER_NAMES,
                    onValueChange = { sttProvider = it }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ApiKeyField(
                    label = "API Key",
                    value = sttApiKey,
                    showKey = showSttKey,
                    onToggleShow = { showSttKey = !showSttKey },
                    onValueChange = { sttApiKey = it }
                )
                
                if (sttProvider == "sarvam") {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProviderSpinner(
                        label = "Language",
                        value = sttLanguage,
                        options = ProviderPreferences.SARVAM_LANGUAGES.keys.toList(),
                        labels = ProviderPreferences.SARVAM_LANGUAGES,
                        onValueChange = { sttLanguage = it }
                    )
                }
            }

            // TTS Provider
            SettingsCard("Text-to-Speech", Icons.Outlined.VolumeUp) {
                ProviderSpinner(
                    label = "Provider",
                    value = ttsProvider,
                    options = ProviderPreferences.TTS_PROVIDERS,
                    labels = ProviderPreferences.PROVIDER_NAMES,
                    onValueChange = { ttsProvider = it }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ApiKeyField(
                    label = "API Key",
                    value = ttsApiKey,
                    showKey = showTtsKey,
                    onToggleShow = { showTtsKey = !showTtsKey },
                    onValueChange = { ttsApiKey = it }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = ttsVoice,
                    onValueChange = { ttsVoice = it },
                    label = { Text("Voice ID", color = TextMut) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors()
                )
            }

            // LLM Provider
            SettingsCard("Language Model", Icons.Outlined.Psychology) {
                ProviderSpinner(
                    label = "Provider",
                    value = llmProvider,
                    options = ProviderPreferences.LLM_PROVIDERS,
                    labels = ProviderPreferences.PROVIDER_NAMES,
                    onValueChange = { llmProvider = it }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ApiKeyField(
                    label = "API Key",
                    value = llmApiKey,
                    showKey = showLlmKey,
                    onToggleShow = { showLlmKey = !showLlmKey },
                    onValueChange = { llmApiKey = it }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                val models = ProviderPreferences.LLM_MODELS[llmProvider] ?: emptyList()
                if (models.isNotEmpty()) {
                    ProviderSpinner(
                        label = "Model",
                        value = llmModel,
                        options = models,
                        labels = null,
                        onValueChange = { llmModel = it }
                    )
                }
            }

            // Reception Message
            SettingsCard("Reception Message", Icons.Outlined.RecordVoiceOver) {
                OutlinedTextField(
                    value = receptionMsg,
                    onValueChange = { receptionMsg = it },
                    label = { Text("What AI says when answering", color = TextMut) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Save Button
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = BgElevated
        ) {
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Settings", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BgElevated)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Primary.copy(alpha = 0.15f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(icon, null, tint = PrimaryLight, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPri)
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun ModeCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Primary.copy(alpha = 0.15f) else BgElevated,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, Border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = if (selected) TextPri else TextSec)
            Text(subtitle, fontSize = 11.sp, color = TextMut)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderSpinner(
    label: String,
    value: String,
    options: List<String>,
    labels: Map<String, String>?,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = labels?.get(value) ?: value,
            onValueChange = {},
            label = { Text(label, color = TextMut) },
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            colors = textFieldColors()
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(labels?.get(opt) ?: opt, color = TextPri) },
                    onClick = { onValueChange(opt); expanded = false }
                )
            }
        }
    }
}

@Composable
fun ApiKeyField(
    label: String,
    value: String,
    showKey: Boolean,
    onToggleShow: () -> Unit,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextMut) },
        placeholder = { Text("Enter API key", color = TextMut) },
        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = onToggleShow) {
                Icon(
                    if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (showKey) "Hide" else "Show",
                    tint = TextMut
                )
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = textFieldColors()
    )
}

@Composable
fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Primary,
    unfocusedBorderColor = Border,
    focusedLabelColor = PrimaryLight,
    unfocusedLabelColor = TextMut,
    cursorColor = PrimaryLight
)
