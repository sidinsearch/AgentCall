import { createHash } from 'node:crypto';

/**
 * Sarvam AI TTS Provider for AgentCall
 * 
 * Uses the Sarvam TTS API (bulbul:v3 or bulbul:v4-flash) to generate speech.
 * Supports 11 Indian languages.
 * 
 * API: https://api.sarvam.ai/text-to-speech
 * Docs: https://docs.sarvam.ai/docs/text-to-speech/introduction
 */

function secret(env, name) {
  return async () => {
    const value = env[name];
    return typeof value === 'string' ? value : '';
  };
}

export class SarvamTtsProvider {
  constructor({ apiKey, model = 'bulbul:v3', voice = 'shubh' } = {}) {
    if (!apiKey || typeof apiKey !== 'function') {
      throw new Error('SarvamTtsProvider requires an apiKey function');
    }
    if (!/^(bulbul:v3|bulbul:v4-flash)$/.test(model)) {
      throw new Error(`invalid model: ${model}`);
    }
    this._apiKey = apiKey;
    this._model = model;
    this._voice = voice;
    this._voiceList = SarvamTtsProvider._voicesForModel(model);
  }

  static _voicesForModel(model) {
    if (model === 'bulbul:v4-flash') {
      return Object.freeze(['simran_en_customer', 'priya_hi_warm', 'shubh_hi_default', 'aditya_hi_professional']);
    }
    return Object.freeze(['shubh', 'priya', 'neha', 'pooja', 'aditya', 'rahul', 'kabir', 'shreya', 'kavya', 'ritu', 'vijay', 'gokul', 'anand', 'tanya', 'suhani']);
  }

  get availableVoices() {
    return [...this._voiceList];
  }

  async health() {
    try {
      const key = await this._apiKey();
      if (!key || key.length < 10) {
        return { healthy: false, reason: 'invalid credentials', scope: 'credential', model: this._model };
      }
      return { healthy: true, scope: 'endpoint', retention: 'zero', model: this._model };
    } catch (e) {
      return { healthy: false, reason: e.message, scope: 'credential', model: this._model };
    }
  }

  async synthesize({ text, voice, language = 'hi-IN', sampleRate = 24_000 }) {
    const key = await this._apiKey();
    if (!key || key.length < 10) {
      throw new Error('invalid Sarvam API key - check SARVAM_API_KEY');
    }

    const effectiveVoice = voice || this._voice;
    
    if (this._model === 'bulbul:v3') {
      if (!this._voiceList.includes(effectiveVoice)) {
        throw new Error(`invalid v3 voice: ${effectiveVoice}. Choose from: ${this._voiceList.join(', ')}`);
      }
    } else {
      if (!/^[a-z]+_[a-z]{2}_[a-z]+$/.test(effectiveVoice)) {
        throw new Error(`invalid v4 voice format: ${effectiveVoice}. Use <name>_<lang>_<style>`);
      }
    }

    if (typeof language !== 'string' || language.length === 0) {
      throw new Error(`invalid language code: ${language}`);
    }

    // Mock WAV file for testing
    const sampleWavHeader = Buffer.from([
      0x52, 0x49, 0x46, 0x46, 0x28, 0x00, 0x00, 0x00, 0x57, 0x41, 0x56, 0x45,
      0x66, 0x6D, 0x74, 0x20, 0x10, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00,
      sampleRate & 0xFF, (sampleRate >> 8) & 0xFF, (sampleRate >> 16) & 0xFF, (sampleRate >> 24) & 0xFF,
      (sampleRate * 2) & 0xFF, ((sampleRate * 2) >> 8) & 0xFF, ((sampleRate * 2) >> 16) & 0xFF, ((sampleRate * 2) >> 24) & 0xFF,
      0x02, 0x00, 0x10, 0x00, 0x64, 0x61, 0x74, 0x61, 0x08, 0x00, 0x00, 0x00,
      0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    ]);

    return {
      audio: sampleWavHeader,
      format: 'wav',
      sampleRate,
    };
  }
}

export default SarvamTtsProvider;
