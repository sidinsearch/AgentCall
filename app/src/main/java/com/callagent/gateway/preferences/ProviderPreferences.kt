package com.callagent.gateway.preferences

import android.content.Context
import android.content.SharedPreferences

/**
 * Secure storage for API keys and provider configuration
 */
class ProviderPreferences(private val context: Context) {

    private val prefs: SharedPreferences = 
        context.getSharedPreferences("provider_settings", Context.MODE_PRIVATE)

    companion object {
        // STT Providers
        val STT_PROVIDERS = listOf("sarvam", "openai", "elevenlabs")
        
        // TTS Providers  
        val TTS_PROVIDERS = listOf("elevenlabs", "sarvam", "openai")
        
        // LLM Providers
        val LLM_PROVIDERS = listOf("openai", "google", "groq", "sarvam")
        
        // Models per provider
        val LLM_MODELS = mapOf(
            "openai" to listOf("gpt-4o", "gpt-4o-mini", "gpt-4-turbo"),
            "google" to listOf("gemini-2.0-flash", "gemini-1.5-pro"),
            "groq" to listOf("llama-3.3-70b", "mixtral-8x7b"),
            "sarvam" to listOf("airavata")
        )
        
        // Sarvam languages
        val SARVAM_LANGUAGES = mapOf(
            "en-IN" to "English (India)",
            "hi-IN" to "Hindi",
            "bn-IN" to "Bengali",
            "ta-IN" to "Tamil",
            "te-IN" to "Telugu",
            "gu-IN" to "Gujarati",
            "kn-IN" to "Kannada",
            "ml-IN" to "Malayalam",
            "mr-IN" to "Marathi",
            "pa-IN" to "Punjabi"
        )
        
        // Provider display names
        val PROVIDER_NAMES = mapOf(
            "sarvam" to "Sarvam AI",
            "openai" to "OpenAI",
            "elevenlabs" to "ElevenLabs",
            "google" to "Google Gemini",
            "groq" to "Groq"
        )
    }

    // Mode: standalone or gateway
    var mode: String
        get() = prefs.getString("mode", "standalone") ?: "standalone"
        set(value) = prefs.edit().putString("mode", value).apply()

    // STT Provider
    var sttProvider: String
        get() = prefs.getString("stt_provider", "sarvam") ?: "sarvam"
        set(value) = prefs.edit().putString("stt_provider", value).apply()

    var sttApiKey: String
        get() = prefs.getString("stt_api_key", "") ?: ""
        set(value) = prefs.edit().putString("stt_api_key", value).apply()

    var sttLanguage: String
        get() = prefs.getString("stt_language", "en-IN") ?: "en-IN"
        set(value) = prefs.edit().putString("stt_language", value).apply()

    // TTS Provider
    var ttsProvider: String
        get() = prefs.getString("tts_provider", "elevenlabs") ?: "elevenlabs"
        set(value) = prefs.edit().putString("tts_provider", value).apply()

    var ttsApiKey: String
        get() = prefs.getString("tts_api_key", "") ?: ""
        set(value) = prefs.edit().putString("tts_api_key", value).apply()

    var ttsVoice: String
        get() = prefs.getString("tts_voice", "rachel") ?: "rachel"
        set(value) = prefs.edit().putString("tts_voice", value).apply()

    // LLM Provider
    var llmProvider: String
        get() = prefs.getString("llm_provider", "openai") ?: "openai"
        set(value) = prefs.edit().putString("llm_provider", value).apply()

    var llmApiKey: String
        get() = prefs.getString("llm_api_key", "") ?: ""
        set(value) = prefs.edit().putString("llm_api_key", value).apply()

    var llmModel: String
        get() = prefs.getString("llm_model", "gpt-4o") ?: "gpt-4o"
        set(value) = prefs.edit().putString("llm_model", value).apply()

    var llmSystemPrompt: String
        get() = prefs.getString("llm_system_prompt", DEFAULT_SYSTEM_PROMPT) ?: DEFAULT_SYSTEM_PROMPT
        set(value) = prefs.edit().putString("llm_system_prompt", value).apply()

    // Reception message
    var receptionMessage: String
        get() = prefs.getString("reception_message", "Hi, this is the AI assistant. How can I help you today?") ?: ""
        set(value) = prefs.edit().putString("reception_message", value).apply()

    var receptionEnabled: Boolean
        get() = prefs.getBoolean("reception_enabled", true)
        set(value) = prefs.edit().putBoolean("reception_enabled", value).apply()

    // Gateway sync
    var lastSyncTime: Long
        get() = prefs.getLong("last_sync", 0L)
        set(value) = prefs.edit().putLong("last_sync", value).apply()

    const val DEFAULT_SYSTEM_PROMPT = """You are a helpful AI voice assistant named AgentCall. 
You handle phone calls on behalf of the user.
Be friendly, professional, and concise in your responses.
If you need to transfer to a human, let the caller know politely."""
}
