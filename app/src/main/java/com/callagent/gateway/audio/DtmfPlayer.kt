package com.callagent.gateway.audio

import android.content.Context
import android.media.ToneGenerator
import android.media.AudioManager
import java.util.concurrent.ConcurrentHashMap

/**
 * DTMF (Dual-Tone Multi-Frequency) tone player for dialpad
 * 
 * Each key on a phone keypad generates two simultaneous tones:
 * - A low-frequency tone (row select)
 * - A high-frequency tone (column select)
 */
class DtmfPlayer(private val context: Context) {
    
    private val toneGenerator: ToneGenerator by lazy {
        ToneGenerator(AudioManager.STREAM_DTMF, TONE_VOLUME)
    }
    
    private val activeTones = ConcurrentHashMap<Int, Boolean>()
    
    companion object {
        private const val TONE_VOLUME = 80  // 0-100
        private const val TONE_DURATION_MS = 150
        
        // DTMF tone frequencies
        // Format: (lowFreq, highFreq)
        private val DTMF_FREQUENCIES = mapOf(
            '1' to Pair(697, 1209),
            '2' to Pair(697, 1336),
            '3' to Pair(697, 1477),
            '4' to Pair(770, 1209),
            '5' to Pair(770, 1336),
            '6' to Pair(770, 1477),
            '7' to Pair(852, 1209),
            '8' to Pair(852, 1336),
            '9' to Pair(852, 1477),
            '*' to Pair(941, 1209),
            '0' to Pair(941, 1336),
            '#' to Pair(941, 1477),
        )
        
        // Android ToneGenerator constants for DTMF
        private val DTMF_TONES = mapOf(
            '1' to ToneGenerator.TONE_DTMF_1,
            '2' to ToneGenerator.TONE_DTMF_2,
            '3' to ToneGenerator.TONE_DTMF_3,
            '4' to ToneGenerator.TONE_DTMF_4,
            '5' to ToneGenerator.TONE_DTMF_5,
            '6' to ToneGenerator.TONE_DTMF_6,
            '7' to ToneGenerator.TONE_DTMF_7,
            '8' to ToneGenerator.TONE_DTMF_8,
            '9' to ToneGenerator.TONE_DTMF_9,
            '*' to ToneGenerator.TONE_DTMF_S,
            '0' to ToneGenerator.TONE_DTMF_0,
            '#' to ToneGenerator.TONE_DTMF_P,
        )
    }
    
    /**
     * Play DTMF tone for a key press
     * @param key The key character (0-9, *, #)
     */
    fun playTone(key: Char) {
        val tone = DTMF_TONES[key] ?: return
        synchronized(this) {
            toneGenerator.startTone(tone, TONE_DURATION_MS)
        }
    }
    
    /**
     * Play a sequence of DTMF tones (for phone number)
     */
    fun playSequence(keys: String, delayMs: Long = 120) {
        keys.forEach { key ->
            playTone(key)
            Thread.sleep(delayMs)
        }
    }
    
    /**
     * Release resources
     */
    fun release() {
        toneGenerator.release()
    }
}
