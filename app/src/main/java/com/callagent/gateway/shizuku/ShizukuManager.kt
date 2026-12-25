package com.callagent.gateway.shizuku

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.ShizukuProvider
import rikka.shizuku.SystemServiceHelper

/**
 * Manager for Shizuku integration.
 * Handles connecting to Shizuku server for privileged operations.
 * 
 * Shizuku allows apps to execute commands with ADB privileges
 * without requiring root, using Wireless Debugging.
 */
class ShizukuManager(private val context: Context) {
    companion object {
        private const val TAG = "ShizukuManager"
        const val REQUEST_CODE = 10101
    }

    sealed class State {
        object NotInstalled : State()
        object NotRunning : State()
        object NotAuthorized : State()
        object Connecting : State()
        object Ready : State()
        data class Error(val message: String) : State()
    }

    private var _state = MutableStateFlow<State>(State.NotInstalled)
    val state: StateFlow<State> = _state.asStateFlow()

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        Log.i(TAG, "Shizuku binder received")
        checkAndRequestPermission()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        Log.w(TAG, "Shizuku binder dead")
        _state.value = State.NotRunning
    }

    private val permissionRequestResultListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        Log.i(TAG, "Permission result: requestCode=$requestCode, grantResult=$grantResult")
        if (grantResult == PackageManager.PERMISSION_GRANTED) {
            _state.value = State.Ready
            grantPermissions()
        } else {
            _state.value = State.NotAuthorized
        }
    }

    init {
        setupShizuku()
    }

    private fun setupShizuku() {
        if (!isShizukuInstalled()) {
            _state.value = State.NotInstalled
            return
        }

        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionRequestResultListener)
    }

    private fun isShizukuInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun checkAndRequestPermission() {
        if (Shizuku.isPreV11()) {
            _state.value = State.Error("Shizuku version too old. Please update Shizuku.")
            return
        }

        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            _state.value = State.Ready
            grantPermissions()
        } else {
            _state.value = State.NotAuthorized
            Shizuku.requestPermission(REQUEST_CODE)
        }
    }

    private fun grantPermissions() {
        try {
            // Use Shizuku to grant protected permissions to our app
            val commands = listOf(
                "pm grant ${context.packageName} android.permission.CAPTURE_AUDIO_OUTPUT",
                "pm grant ${context.packageName} android.permission.MODIFY_AUDIO_ROUTING"
            )
            
            commands.forEach { cmd ->
                try {
                    val result = executeCommand(cmd)
                    Log.i(TAG, "Grant result: $cmd -> $result")
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to grant via: $cmd")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to grant permissions", e)
        }
    }

    fun connect() {
        if (!isShizukuInstalled()) {
            _state.value = State.NotInstalled
            return
        }

        if (Shizuku.pingBinder()) {
            checkAndRequestPermission()
        } else {
            _state.value = State.NotRunning
            // Prompt user to start Shizuku
            try {
                val intent = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                intent?.let { context.startActivity(it) }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to launch Shizuku", e)
            }
        }
    }

    fun executeCommand(command: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val output = process.inputStream.bufferedReader().readText()
            val error = process.errorStream.bufferedReader().readText()
            process.waitFor()
            
            if (error.isNotEmpty() && output.isEmpty()) {
                "ERROR: $error"
            } else {
                output.ifEmpty { "SUCCESS" }
            }
        } catch (e: Exception) {
            "ERROR: ${e.message}"
        }
    }

    val isReady: Boolean
        get() = _state.value is State.Ready

    /**
     * Get Shizuku installation instructions for the user.
     */
    fun getInstallInstructions(): String {
        return """
            To enable call recording without root:
            
            1. Install Shizuku from Play Store
               https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api
            
            2. Open Shizuku app and follow setup wizard
               - For Android 11+: Use Wireless Debugging
               - For Android 8-10: Use ADB via computer
            
            3. Start Shizuku service
            
            4. Come back to AgentCall and grant permission
            
            Your recordings will be captured directly from the call audio stream
            with both sides of the conversation.
        """.trimIndent()
    }

    fun cleanup() {
        try {
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeBinderDeadListener(binderDeadListener)
            Shizuku.removeRequestPermissionResultListener(permissionRequestResultListener)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cleanup listeners", e)
        }
    }
}
