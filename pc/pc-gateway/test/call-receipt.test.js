import test from 'node:test';
import assert from 'node:assert/strict';
import { createReceiptSigner, signCallReceipt, verifyCallReceipt } from '../src/call-receipt.js';

test('signs and verifies a privacy-preserving call receipt', () => {
  const signer = createReceiptSigner({ controllerSecret: Buffer.alloc(32, 7) });
  const receipt = signCallReceipt({
    signer,
    manifest: {
      schemaVersion: 1,
      callId: 'call-1',
      consent: { recorded: true, policy: 'all-party' },
      outcome: 'ended',
      complete: true,
      hashes: { 'events.jsonl': 'a'.repeat(64), 'remote.wav': 'b'.repeat(64) },
    },
    call: {
      direction: 'outgoing',
      startedAt: '2026-12-06T12:00:00.000Z',
      endedAt: '2026-12-06T12:01:00.000Z',
      participant: { hash: 'c'.repeat(64), last4: '1234' },
    },
  });

  assert.equal(receipt.schemaVersion, 1);
  assert.equal(receipt.payload.callId, 'call-1');
  assert.equal(receipt.payload.participant.last4, '1234');
  assert.equal(receipt.payload.participant.number, undefined);
  assert.equal(verifyCallReceipt(receipt), true);
  assert.equal(verifyCallReceipt({ ...receipt, signature: `${receipt.signature}x` }), false);
});

test('rejects a receipt whose signed payload was changed', () => {
  const signer = createReceiptSigner({ controllerSecret: Buffer.alloc(32, 8) });
  const receipt = signCallReceipt({
    signer,
    manifest: { schemaVersion: 1, callId: 'call-2', consent: { recorded: true }, outcome: 'ended', complete: true, hashes: {} },
    call: { direction: 'incoming', startedAt: '2026-12-06T12:00:00.000Z', endedAt: '2026-12-06T12:01:00.000Z' },
  });
  const changed = { ...receipt, payload: { ...receipt.payload, outcome: 'gateway_stopped' } };
  assert.equal(verifyCallReceipt(changed), false);
});
