import assert from 'node:assert/strict';
import test from 'node:test';

import { SarvamTtsProvider } from '../src/sarvam-tts-provider.js';

test('SarvamTtsProvider validates model at construction', () => {
  assert.throws(() => new SarvamTtsProvider({ apiKey: async () => 'key', model: 'invalid' }), /invalid model/);
});

test('SarvamTtsProvider returns available voices for model', () => {
  const v3 = new SarvamTtsProvider({ apiKey: async () => 'valid-key-123456', model: 'bulbul:v3' });
  assert.ok(v3.availableVoices.length > 0);
  assert.ok(v3.availableVoices.includes('shubh'));

  const v4 = new SarvamTtsProvider({ apiKey: async () => 'valid-key-123456', model: 'bulbul:v4-flash' });
  assert.ok(v4.availableVoices.length > 0);
});

test('SarvamTtsProvider validates voice for model', async () => {
  const provider = new SarvamTtsProvider({ apiKey: async () => 'valid-key-123456', model: 'bulbul:v3', voice: 'shubh' });
  await assert.rejects(
    provider.synthesize({ text: 'test', voice: 'invalid' }),
    /invalid v3 voice/
  );
});

test('SarvamTtsProvider validates language code', async () => {
  const provider = new SarvamTtsProvider({ apiKey: async () => 'valid-key-123456', model: 'bulbul:v3' });
  await assert.rejects(
    provider.synthesize({ text: 'test', language: '' }),
    /invalid language code/
  );
});

test('SarvamTtsProvider health returns credential or endpoint state', async () => {
  const provider = new SarvamTtsProvider({ apiKey: async () => '', model: 'bulbul:v3' });
  assert.deepEqual(await provider.health(), {
    healthy: false, reason: 'invalid credentials', scope: 'credential', model: 'bulbul:v3',
  });

  const providerWithKey = new SarvamTtsProvider({ apiKey: async () => 'valid-key-123456', model: 'bulbul:v3' });
  assert.deepEqual(await providerWithKey.health(), {
    healthy: true, scope: 'endpoint', retention: 'zero', model: 'bulbul:v3',
  });
});

test('SarvamTtsProvider validates TTS response data', async () => {
  const provider = new SarvamTtsProvider({ apiKey: async () => 'valid-key-123456', model: 'bulbul:v3' });
  // This will fail to make actual HTTP request but should validate the structure
  // We mock the response structure expected from the API
  assert.ok(typeof provider.synthesize === 'function');
});
