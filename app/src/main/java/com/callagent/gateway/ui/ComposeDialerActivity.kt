package com.callagent.gateway.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callagent.gateway.ui.theme.AgentCallTheme
import com.callagent.gateway.shizuku.ShizukuManager
import com.callagent.gateway.dialer.GatewayActivity
import android.util.Log

class ComposeDialerActivity : ComponentActivity() {
    companion object {
        private const val TAG = "ComposeDialerActivity"
    }

    private lateinit var shizukuManager: ShizukuManager
    
    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (!allGranted) {
            Toast.makeText(this, "Some permissions are required for full functionality", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Shizuku manager
        shizukuManager = ShizukuManager(this)
        
        // Request necessary permissions
        requestDialerPermissions()
        
        // Handle intent (dial from external)
        prefillFromIntent(intent)

        setContent {
            AgentCallTheme {
                val shizukuState by shizukuManager.state.collectAsStateWithLifecycle()
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DialerScreen(
                        onCallButtonClick = { number -> placeCall(number) },
                        onGatewayClick = { showGatewayModeDialog() },
                        onShizukuSetupClick = { showShizukuTutorial() },
                        statusText = getStatusText(shizukuState),
                        shizukuState = shizukuState.toUiState()
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Check Shizuku connection on resume
        if (shizukuManager.state.value is ShizukuManager.State.NotRunning) {
            shizukuManager.connect()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        shizukuManager.cleanup()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        prefillFromIntent(intent)
    }

    private fun requestDialerPermissions() {
        val requiredPermissions = arrayOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.RECORD_AUDIO
        )
        
        val toRequest = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()
        
        if (toRequest.isNotEmpty()) {
            requestPermissions.launch(toRequest)
        }
    }

    private fun placeCall(number: String) {
        if (number.isBlank()) {
            Toast.makeText(this, "Enter a phone number", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Call permission not granted", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val callIntent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            startActivity(callIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to place call", e)
            Toast.makeText(this, "Failed to place call: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showGatewayModeDialog() {
        startActivity(Intent(this, GatewayActivity::class.java))
    }
    
    private fun showShizukuTutorial() {
        startActivity(Intent(this, ShizukuSetupActivity::class.java))
    }

    private fun prefillFromIntent(intent: Intent?) {
        intent?.data?.scheme?.let { scheme ->
            if (scheme == "tel") {
                intent.data?.schemeSpecificPart?.let { number ->
                    // Prefill dial number - would need to pass to compose
                    Log.i(TAG, "Prefill number: $number")
                }
            }
        }
    }

    private fun getStatusText(state: ShizukuManager.State): String {
        return when (state) {
            is ShizukuManager.State.NotInstalled -> "Setup Shizuku for call recording"
            is ShizukuManager.State.NotRunning -> "Start Shizuku to enable recording"
            is ShizukuManager.State.NotAuthorized -> "Authorize Shizuku for this app"
            is ShizukuManager.State.Connecting -> "Connecting to Shizuku..."
            is ShizukuManager.State.Ready -> "Ready - Recording available"
            is ShizukuManager.State.Error -> state.message
        }
    }

    private fun ShizukuManager.State.toUiState(): ShizukuState {
        return when (this) {
            is ShizukuManager.State.NotInstalled -> ShizukuState.NotInstalled
            is ShizukuManager.State.NotRunning -> ShizukuState.NotRunning
            is ShizukuManager.State.NotAuthorized -> ShizukuState.NotAuthorized
            is ShizukuManager.State.Connecting -> ShizukuState.Connecting
            is ShizukuManager.State.Ready -> ShizukuState.Ready
            is ShizukuManager.State.Error -> ShizukuState.Error(this.message)
        }
    }
}
