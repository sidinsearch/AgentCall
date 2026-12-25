// IShizukuAudioService.aidl
package com.callagent.gateway.shizuku;

/**
 * Interface for privileged audio operations via Shizuku.
 * Runs in shell UID 2000 context with CAPTURE_AUDIO_OUTPUT permission.
 */
interface IShizukuAudioService {
    /**
     * Start capturing call audio (VOICE_CALL audio source).
     * Requires CAPTURE_AUDIO_OUTPUT which is only available to shell/system.
     * @param outputPath Path where to write the PCM/WAV recording
     * @param sampleRate Sample rate (typically 48000)
     * @param channels Number of channels (1=mono, 2=stereo)
     * @return Audio capture session ID, or -1 on error
     */
    long startCallAudioCapture(String outputPath, int sampleRate, int channels);
    
    /**
     * Stop capturing call audio.
     * @param sessionId The session ID returned by startCallAudioCapture
     * @return true if stopped successfully
     */
    boolean stopCallAudioCapture(long sessionId);
    
    /**
     * Check if the service is running with shell privileges.
     * @return true if running as shell UID 2000
     */
    boolean isPrivileged();
    
    /**
     * Grant protected permissions to this app via pm grant.
     * @return true if all grants succeeded
     */
    boolean grantProtectedPermissions();
    
    /**
     * Execute a shell command and return the output.
     * @param command The shell command to execute
     * @return Command output or error message
     */
    String executeCommand(String command);
    
    /**
     * Cleanup and exit the service.
     */
    void destroy();
}
