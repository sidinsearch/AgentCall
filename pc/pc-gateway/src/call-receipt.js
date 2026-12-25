import {
  createHash, createPrivateKey, createPublicKey, sign, verify,
} from 'node:crypto';

const SEED_PREFIX = Buffer.from('AgentCall call receipt signing key v1\0', 'utf8');
const HEX64_RE = /^[a-f0-9]{64}$/;
const CALL_ID_RE = /^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$/;
const KEY_PREFIX = Buffer.from('302e020100300506032b657004220420', 'hex');

function canonicalJson(value) {
  if (Array.isArray(value)) return `[${value.map(canonicalJson).join(',')}]`;
  if (value && typeof value === 'object') {
    return `{${Object.keys(value).sort().filter((key) => value[key] !== undefined)
      .map((key) => `${JSON.stringify(key)}:${canonicalJson(value[key])}`).join(',')}}`;
  }
  return JSON.stringify(value);
}

function seedFromSecret(controllerSecret) {
  if (!Buffer.isBuffer(controllerSecret) || controllerSecret.length !== 32) {
    throw new Error('controller secret must be exactly 32 bytes');
  }
  return createHash('sha256').update(SEED_PREFIX).update(controllerSecret).digest();
}

function privateKeyFromSeed(seed) {
  return createPrivateKey({ key: Buffer.concat([KEY_PREFIX, seed]), format: 'der', type: 'pkcs8' });
}

function publicKeyText(privateKey) {
  return createPublicKey(privateKey).export({ format: 'der', type: 'spki' }).toString('base64url');
}

function signedBytes(payload) {
  return Buffer.from(canonicalJson(payload), 'utf8');
}

function hashesFromManifest(manifest) {
  const hashes = manifest?.hashes;
  if (!hashes || typeof hashes !== 'object' || Array.isArray(hashes)) return {};
  return Object.fromEntries(Object.entries(hashes)
    .filter(([name, value]) => typeof name === 'string' && /^[a-z0-9._-]{1,64}$/i.test(name)
      && typeof value === 'string' && HEX64_RE.test(value))
    .sort(([left], [right]) => left.localeCompare(right)));
}

export function createReceiptSigner({ controllerSecret } = {}) {
  const privateKey = privateKeyFromSeed(seedFromSecret(controllerSecret));
  return Object.freeze({
    algorithm: 'Ed25519',
    publicKey: publicKeyText(privateKey),
    sign(payload) {
      return sign(null, signedBytes(payload), privateKey).toString('base64url');
    },
  });
}

export function signCallReceipt({ signer, manifest, call } = {}) {
  if (!signer || typeof signer.sign !== 'function' || typeof signer.publicKey !== 'string') {
    throw new Error('receipt signer is required');
  }
  if (!CALL_ID_RE.test(manifest?.callId ?? '')) throw new Error('receipt call id is invalid');
  const payload = {
    schemaVersion: 1,
    callId: manifest.callId,
    direction: typeof call?.direction === 'string' ? call.direction : null,
    startedAt: typeof call?.startedAt === 'string' ? call.startedAt : null,
    endedAt: typeof call?.endedAt === 'string' ? call.endedAt : null,
    outcome: typeof manifest.outcome === 'string' ? manifest.outcome : 'unknown',
    complete: manifest.complete === true,
    consent: manifest.consent?.recorded === true
      ? { recorded: true, policy: manifest.consent.policy ?? null }
      : { recorded: false },
    participant: call?.participant && typeof call.participant === 'object'
      ? { hash: call.participant.hash ?? null, last4: call.participant.last4 ?? null }
      : null,
    hashes: hashesFromManifest(manifest),
  };
  return Object.freeze({
    schemaVersion: 1,
    algorithm: signer.algorithm,
    publicKey: signer.publicKey,
    payload,
    signature: signer.sign(payload),
  });
}

export function verifyCallReceipt(receipt) {
  try {
    if (receipt?.schemaVersion !== 1 || receipt.algorithm !== 'Ed25519'
        || typeof receipt.publicKey !== 'string' || typeof receipt.signature !== 'string'
        || !receipt.payload || receipt.payload.schemaVersion !== 1) return false;
    const publicKey = createPublicKey({
      key: Buffer.from(receipt.publicKey, 'base64url'), format: 'der', type: 'spki',
    });
    return verify(null, signedBytes(receipt.payload), publicKey, Buffer.from(receipt.signature, 'base64url'));
  } catch {
    return false;
  }
}

export { canonicalJson };
