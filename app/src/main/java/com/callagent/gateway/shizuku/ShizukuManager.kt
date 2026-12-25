package com.callagent.gateway.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.ShizukuProvider
import rikka.shizuku.SystemServiceHelper

/**
 * Manager for Shizuku integration.
 * Handles connecting to Shizuku server and binding to privileged UserService.
 */
class ShizukuManager(private val context: Context) {
    companion object {
        private const val TAG = "ShizukuManager"
        private const val SERVICE_NAME = "com.callagent.gateway.shizuku.ShizukuAudioService"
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

    private var audioService: IShizukuAudioService? = null
    private var isBound = false

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        Log.i(TAG, "Shizuku binder received")
        checkAndRequestPermission()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        Log.w(TAG, "Shizuku binder dead")
        _state.value = State.NotRunning
        audioService = null
        isBound = false
    }

    private val permissionRequestResultListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        Log.i(TAG, "Permission result: requestCode=$requestCode, grantResult=$grantResult")
        if (grantResult == PackageManager.PERMISSION_GRANTED) {
            bindUserService()
        } else {
            _state.value = State.NotAuthorized
        }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            Log.i(TAG, "UserService connected")
            audioService = IShizukuAudioService.Stub.asInterface(service)
            isBound = true
            _state.value = State.Ready
            
            // Grant permissions on connect
            audioService?.grantProtectedPermissions()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            Log.w(TAG, "UserService disconnected")
            audioService = null
            isBound = false
            _state.value = State.NotRunning
        }
    }

    init {
        setupShizuku()
    }

    private fun setupShizuku() {
        // Check if Shizuku is installed
        if (!isShizukuInstalled()) {
            _state.value = State.NotInstalled
            return
        }

        // Add listeners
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
            // Old Shizuku version
            _state.value = State.Error("Shizuku version too old. Please update Shizuku.")
            return
        }

        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            bindUserService()
        } else {
            _state.value = State.NotAuthorized
            Shizuku.requestPermission(REQUEST_CODE)
        }
    }

    private fun bindUserService() {
        _state.value = State.Connecting

        try {
            val args = Shizuku.UserServiceArgs(
                ComponentName(context, ShizukuAudioService::class.java)
            ).apply {
                daemon = true
                processName = "shizuku_audio"
                debug = false
                version = 1
                tag = "ShizukuAudio"
            }

            val result = Shizuku.bindUserService(
                args,
                serviceConnection,
                Context.BIND_AUTO_CREATE or Context.BIND_ABOVE_CLIENT
            )

            if (!result) {
                _state.value = State.Error("Failed to bind UserService")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to bind UserService", e)
            _state.value = State.Error(e.message ?: "Unknown error")
        }
    }

    fun connect() {
        if (isShizukuInstalled()) {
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
        } else {
            _state.value = State.NotInstalled
        }
    }

    fun disconnect() {
        if (isBound) {
            try {
                Shizuku.unbindUserService(
                    Shizuku.UserServiceArgs(
                        ComponentName(context, ShizukuAudioService::class.java)
                    ),
                    serviceConnection,
                    true
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to unbind UserService", e)
            }
            audioService = null
            isBound = false
        }
    }

    fun isPrivileged(): Boolean {
        return audioService?.isPrivileged ?: false
    }

    fun startCallRecording(outputPath: String, sampleRate: Int = 48000, channels: Int = 1): Long {
        return audioService?.startCallAudioCapture(outputPath, sampleRate, channels) ?: -1L
    }

    fun stopCallRecording(sessionId: Long): Boolean {
        return audioService?.stopCallAudioCapture(sessionId) ?: false
    }

    fun executeCommand(command: String): String {
        return audioService?.executeCommand(command) ?: "ERROR: Service not connected"
    }

    val isReady: Boolean
        get() = _state.value is State.Ready && audioService != null

    /**
     * Get Shizuku installation instructions for the user.
     */
    fun getInstallInstructions(): String {
        return """
            To enable call recording without root:
            
            1. Install Shizuku from Play Store or GitHub
               https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api
               https://github.com/RikkaApps/Shizuku-release
            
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
        disconnect()
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionRequestResultListener)
    }
}

// Workaround for PackageManager not being imported
private object PackageManager {
    const val PERMISSION_GRANTED = 0
}
