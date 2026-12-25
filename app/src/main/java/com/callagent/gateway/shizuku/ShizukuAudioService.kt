package com.callagent.gateway.shizuku

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Environment
import android.os.RemoteException
import android.util.Log
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.system.exitProcess

/**
 * Shizuku UserService implementation for privileged audio capture.
 * Runs in shell UID 2000 context with CAPTURE_AUDIO_OUTPUT permission.
 * 
 * This allows call recording without root by executing AudioRecord
 * in the context of com.android.shell which has protected permissions.
 */
class ShizukuAudioService : IShizukuAudioService.Stub() {
    companion object {
        private const val TAG = "ShizukuAudioService"
        private const val SAMPLE_RATE = 48000
        private const val CHANNEL_CONFIG_MONO = AudioFormat.CHANNEL_IN_MONO
        private const val CHANNEL_CONFIG_STEREO = AudioFormat.CHANNEL_IN_STEREO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    private val captureSessions = ConcurrentHashMap<Long, AudioCaptureSession>()
    private val executor = Executors.newCachedThreadPool()
    private var nextSessionId = 1L

    constructor() {
        Log.i(TAG, "ShizukuAudioService constructed")
    }

    constructor(context: Context) {
        Log.i(TAG, "ShizukuAudioService constructed with Context: $context")
    }

    override fun isPrivileged(): Boolean {
        // Check if we're running as shell UID 2000
        val uid = android.os.Process.myUid()
        val privileged = uid == 2000 || uid == 0 // shell or root
        Log.i(TAG, "isPrivileged: uid=$uid, privileged=$privileged")
        return privileged
    }

    override fun grantProtectedPermissions(): Boolean {
        if (!isPrivileged()) {
            Log.e(TAG, "Not running as privileged user")
            return false
        }

        return try {
            val commands = listOf(
                "pm grant com.callagent.gateway android.permission.CAPTURE_AUDIO_OUTPUT",
                "pm grant com.callagent.gateway android.permission.MODIFY_AUDIO_ROUTING",
                "pm grant com.callagent.gateway android.permission.CALL_AUDIO_INTERCEPTION",
                "cmd appops set com.callagent.gateway CAPTURE_AUDIO_OUTPUT allow",
                "cmd appops set com.callagent.gateway RECORD_AUDIO allow"
            )

            var allSucceeded = true
            commands.forEach { cmd ->
                val result = executeCommandInternal(cmd)
                if (result.contains("Error") || result.contains("not allowed")) {
                    Log.w(TAG, "Grant failed: $cmd -> $result")
                    allSucceeded = false
                } else {
                    Log.i(TAG, "Grant succeeded: $cmd")
                }
            }
            allSucceeded
        } catch (e: Exception) {
            Log.e(TAG, "Failed to grant permissions", e)
            false
        }
    }

    override fun startCallAudioCapture(outputPath: String, sampleRate: Int, channels: Int): Long {
        Log.i(TAG, "startCallAudioCapture: outputPath=$outputPath, sampleRate=$sampleRate, channels=$channels")

        if (!isPrivileged()) {
            Log.e(TAG, "Cannot start capture - not running as privileged user")
            return -1
        }

        val sessionId = nextSessionId++
        
        return try {
            val channelConfig = if (channels == 2) CHANNEL_CONFIG_STEREO else CHANNEL_CONFIG_MONO
            val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, AUDIO_FORMAT)

            if (bufferSize == AudioRecord.ERROR || bufferSize == AudioRecord.ERROR_BAD_VALUE) {
                Log.e(TAG, "Invalid buffer size")
                return -1
            }

            val audioRecord = AudioRecord(
                MediaRecorder.AudioSource.VOICE_CALL,  // This requires CAPTURE_AUDIO_OUTPUT
                sampleRate,
                channelConfig,
                AUDIO_FORMAT,
                bufferSize * 2
            )

            if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                Log.e(TAG, "AudioRecord not initialized")
                return -1
            }

            val outputFile = File(outputPath)
            outputFile.parentFile?.mkdirs()
            val fileOutput = FileOutputStream(outputFile)

            // Write WAV header (will update size later)
            writeWavHeader(fileOutput, sampleRate, channels, 0)

            val session = AudioCaptureSession(
                id = sessionId,
                audioRecord = audioRecord,
                outputStream = fileOutput,
                file = outputFile,
                sampleRate = sampleRate,
                channels = channels
            )
            captureSessions[sessionId] = session

            audioRecord.startRecording()
            session.isRecording = true

            // Start capture thread
            executor.execute {
                val buffer = ByteArray(bufferSize)
                var totalBytes = 0L

                while (session.isRecording && audioRecord.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    val read = audioRecord.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        fileOutput.write(buffer, 0, read)
                        totalBytes += read
                    }
                }

                // Update WAV header with actual size
                session.totalBytes = totalBytes
                updateWavHeader(outputFile, totalBytes, sampleRate, channels)
                fileOutput.close()
                audioRecord.stop()
                audioRecord.release()
                
                Log.i(TAG, "Capture ended: sessionId=$sessionId, totalBytes=$totalBytes")
            }

            sessionId
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start capture", e)
            -1
        }
    }

    override fun stopCallAudioCapture(sessionId: Long): Boolean {
        Log.i(TAG, "stopCallAudioCapture: sessionId=$sessionId")

        val session = captureSessions.remove(sessionId) ?: return false
        
        return try {
            session.isRecording = false
            Thread.sleep(100) // Allow capture thread to finish
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop capture", e)
            false
        }
    }

    override fun executeCommand(command: String): String {
        return executeCommandInternal(command)
    }

    override fun destroy() {
        Log.i(TAG, "destroy")
        
        // Stop all active captures
        captureSessions.keys.toList().forEach { sessionId ->
            stopCallAudioCapture(sessionId)
        }
        
        executor.shutdownNow()
        exitProcess(0)
    }

    private fun executeCommandInternal(command: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val output = process.inputStream.bufferedReader().readText()
            val error = process.errorStream.bufferedReader().readText()
            process.waitFor()
            
            if (error.isNotEmpty()) {
                "ERROR: $error"
            } else {
                output.ifEmpty { "SUCCESS" }
            }
        } catch (e: Exception) {
            "ERROR: ${e.message}"
        }
    }

    private fun writeWavHeader(output: FileOutputStream, sampleRate: Int, channels: Int, dataLength: Long) {
        val byteRate = sampleRate * channels * 2 // 16-bit = 2 bytes
        val blockAlign = channels * 2

        val header = ByteArray(44)
        // RIFF header
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        // File size - 8 (will be updated later)
        writeInt(header, 4, (dataLength + 36).toInt())
        // WAVE
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        // fmt chunk
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        writeInt(header, 16, 16) // chunk size
        writeShort(header, 20, 1.toShort()) // PCM format
        writeShort(header, 22, channels.toShort())
        writeInt(header, 24, sampleRate)
        writeInt(header, 28, byteRate)
        writeShort(header, 32, blockAlign.toShort())
        writeShort(header, 34, 16.toShort()) // bits per sample
        // data chunk
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        writeInt(header, 40, dataLength.toInt())

        output.write(header)
    }

    private fun updateWavHeader(file: File, dataLength: Long, sampleRate: Int, channels: Int) {
        val randomAccess = java.io.RandomAccessFile(file, "rw")
        randomAccess.seek(4)
        writeInt(randomAccess, (dataLength + 36).toInt())
        randomAccess.seek(40)
        writeInt(randomAccess, dataLength.toInt())
        randomAccess.close()
    }

    private fun writeInt(buffer: ByteArray, offset: Int, value: Int) {
        buffer[offset] = (value and 0xFF).toByte()
        buffer[offset + 1] = ((value shr 8) and 0xFF).toByte()
        buffer[offset + 2] = ((value shr 16) and 0xFF).toByte()
        buffer[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShort(buffer: ByteArray, offset: Int, value: Short) {
        buffer[offset] = (value.toInt() and 0xFF).toByte()
        buffer[offset + 1] = ((value.toInt() shr 8) and 0xFF).toByte()
    }

    private fun writeInt(randomAccess: java.io.RandomAccessFile, value: Int) {
        randomAccess.write(value and 0xFF)
        randomAccess.write((value shr 8) and 0xFF)
        randomAccess.write((value shr 16) and 0xFF)
        randomAccess.write((value shr 24) and 0xFF)
    }

    data class AudioCaptureSession(
        val id: Long,
        val audioRecord: AudioRecord,
        val outputStream: FileOutputStream,
        val file: File,
        val sampleRate: Int,
        val channels: Int,
        var isRecording: Boolean = false,
        var totalBytes: Long = 0
    )
}
