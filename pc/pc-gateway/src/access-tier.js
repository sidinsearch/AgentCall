/**
 * AgentCall access tiers.
 *
 * Root/Magisk is required by AgentCall only for the direct cellular audio
 * capture and injection path (CAPTURE_AUDIO_OUTPUT / MODIFY_AUDIO_ROUTING on
 * the live VOICE_CALL uplink and downlink).  Every other capability the product
 * needs is reachable by an ordinary, Play-installable APK:
 *
 *   screen   — CallScreeningService, selected through the call-screening role.
 *              Blocks, identifies, and annotates calls before ringing.  No
 *              audio.
 *   forward  — CallRedirectionService, selected through the call-redirection
 *              role, plus carrier call forwarding.  Routes a call to another
 *              destination or a self-managed PhoneAccount.  No audio.
 *   managed  — a self-managed ConnectionService owning its own PhoneAccount.
 *              The app both originates and terminates the call, so it holds the
 *              full audio path for that call by construction.  No cellular
 *              audio interception is involved, because the app owns the call.
 *   cellular — direct capture and injection on an active cellular call.
 *              Requires a privileged or root/Magisk install.
 *
 * The tier is a property of the negotiated device capabilities, never an
 * assumption.  A device that cannot prove a tier must report it as
 * unavailable so the host fails closed instead of pretending.
 */

export const ACCESS_TIERS = Object.freeze(['screen', 'forward', 'managed', 'cellular']);

const TIER_INDEX = new Map(ACCESS_TIERS.map((tier, index) => [tier, index]));

const CAPABILITY_RE = /^[a-z0-9][a-z0-9._-]{0,63}$/;

/**
 * Capability strings the Android side advertises.  The `tier_*` capabilities
 * are what the host uses to place a device on a tier; everything else is
 * feature-level and unchanged from the original handshake.
 */
export const TIER_CAPABILITIES = Object.freeze({
  screen: 'tier_screen_v1',
  forward: 'tier_forward_v1',
  managed: 'tier_managed_v1',
  cellular: 'tier_cellular_v1',
});

export function tierRank(tier) {
  return TIER_INDEX.has(tier) ? TIER_INDEX.get(tier) : -1;
}

/**
 * Derive the negotiated access tier from the capability strings a device
 * reported.  The tier is the highest one the device proves it holds.
 *
 * Returns 'screen' as the floor because call screening is the only role an
 * ordinary app can always be granted, and every tier above it is additive.
 */
export function deriveAccessTier(capabilities) {
  const values = new Set(Array.isArray(capabilities) ? capabilities.filter((value) => typeof value === 'string') : []);
  let tier = 'screen';
  for (const candidate of ACCESS_TIERS) {
    if (values.has(TIER_CAPABILITIES[candidate]) && tierRank(candidate) > tierRank(tier)) {
      tier = candidate;
    }
  }
  return tier;
}

/**
 * What a given tier actually permits.  This is the single place where the
 * product states what it can and cannot do, so no caller has to re-derive it.
 */
const TIER_FEATURES = Object.freeze({
  screen: Object.freeze({
    screen: true,
    redirect: false,
    fullDuplexAudio: false,
    cellularAudio: false,
    recordCallAudio: false,
    originateCalls: false,
  }),
  forward: Object.freeze({
    screen: true,
    redirect: true,
    fullDuplexAudio: false,
    cellularAudio: false,
    recordCallAudio: false,
    originateCalls: false,
  }),
  managed: Object.freeze({
    screen: true,
    redirect: true,
    fullDuplexAudio: true,
    cellularAudio: false,
    recordCallAudio: true,
    originateCalls: true,
  }),
  cellular: Object.freeze({
    screen: true,
    redirect: true,
    fullDuplexAudio: true,
    cellularAudio: true,
    recordCallAudio: true,
    originateCalls: true,
  }),
});

export function tierFeatures(tier) {
  return TIER_FEATURES[tier] ?? TIER_FEATURES.screen;
}

/**
 * Full capability negotiation record, exposed to hosts and operators so the
 * active tier is never implicit.
 */
export function describeAccess({ capabilities = [], runtimeIdentity = null } = {}) {
  const values = Array.isArray(capabilities)
    ? capabilities.filter((value) => typeof value === 'string' && CAPABILITY_RE.test(value)).sort()
    : [];
  const tier = deriveAccessTier(values);
  return {
    tier,
    features: tierFeatures(tier),
    capabilities: values,
    ...(runtimeIdentity && typeof runtimeIdentity === 'object' ? { runtimeIdentity } : {}),
  };
}

/**
 * Whether a requested operation is permitted at a tier.  Used to fail closed
 * on the host before any command reaches a device.
 */
export function tierAllows(tier, feature) {
  const features = tierFeatures(tier);
  return features[feature] === true;
}

/**
 * Human-readable reason used in status surfaces and refusals.
 */
export function tierRequirement(feature) {
  switch (feature) {
    case 'cellularAudio':
      return 'direct cellular call audio requires a privileged (Magisk/root) install';
    case 'fullDuplexAudio':
    case 'recordCallAudio':
      return 'full-duplex call audio requires a self-managed call or a privileged install';
    case 'redirect':
      return 'call redirection requires the call-redirection role';
    case 'originateCalls':
      return 'placing calls requires a self-managed connection or a privileged install';
    case 'screen':
      return 'call screening requires the call-screening role';
    default:
      return 'capability is unavailable at the negotiated access tier';
  }
}
