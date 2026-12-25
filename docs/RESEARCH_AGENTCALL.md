# AgentCall findings report

**Research date:** 2026-12-05  
**Repository:** [sidinsearch/AgentCall](https://github.com/sidinsearch/AgentCall)  
**Scope:** source/release inspection, local tests, GitHub metadata, and public market research. Claims about the product are separated from claims made in its own documentation. External claims are linked.

## Executive verdict

AgentCall is not another chatbot. It is an AGPL-3.0-only Android cellular gateway: a qualified Android phone with a SIM supplies the actual phone line; a Windows/Linux computer owns call policy, recording, audio routing, speech providers, desktop UI, and MCP integration for Hermes/OpenClaw. The shipped `main` product is **USB/ADB-only** and is a technically substantial, privacy-oriented power-user tool.

The `cli` branch is a serious but visibly in-progress expansion: network/Tailscale transport, remote pairing, a cloud Linux gateway, and a CLI. It is 67 commits ahead of `main` locally, but it is not the published default branch and its design/implementation are still converging. The branch adds a network transport without changing the core framed protocol, but the project has not yet demonstrated a public network-mode release or broad device qualification.

The realistic opportunity is not to beat hosted voice-agent APIs on generic call automation. It is to own a narrow **self-hosted cellular-call control plane** for technically capable users: phone/SIM ownership, local or bring-your-own AI, inspectable safety policy, MCP, recordings, and remote operation. In 30 days, a working proof can be built; a reliable consumer or enterprise telephony company cannot. The first monetization should be paid installation, device qualification, support, and a hosted control-plane convenience—not an agency that manually operates calls and not a broad “AI receptionist” promise.

## 1. What AgentCall is — verified specifics

### Product boundary

The repository's architecture document defines the supported `main` product as a bridge between **one Android cellular phone and one local Windows/Linux host**. The phone remains the cellular endpoint. The host owns policy, recording, realtime speech, desktop UI, and local agent integration ([`docs/ARCHITECTURE.md`](https://github.com/sidinsearch/AgentCall/blob/main/docs/ARCHITECTURE.md)).

The Android package is `com.callagent.gateway`. Source under `app/` implements the default dialer, Telecom call operations, call UI, USB gateway, protected audio path for a qualified privileged build, controller enrollment, contacts/call-log snapshots, and recording reception. The Magisk package embeds a matched APK and package-specific protected permissions; the repository says it does not disable SELinux ([architecture](https://github.com/sidinsearch/AgentCall/blob/main/docs/ARCHITECTURE.md#android-application)).

The Node gateway under `pc/pc-gateway/src/` owns ADB selection/forwarding, authenticated framed control and PCM/recording traffic, call state, policy/rate limits/emergency blocking, recording manifests, phone-data mirrors, STT/TTS routing, VAD/barge-in, local RPC, and the MCP boundary ([architecture](https://github.com/sidinsearch/AgentCall/blob/main/docs/ARCHITECTURE.md#gateway)).

The desktop is Electron. The repository documents live call state, dialing and call history, incoming/outgoing controls, PC microphone/speaker mode, recording export/sync/delete, speech-provider configuration, and AI-receptionist setup ([architecture](https://github.com/sidinsearch/AgentCall/blob/main/docs/ARCHITECTURE.md#desktop-application)).

The MCP server is local stdio, MCP `2024-11-05`, backed by a local Unix socket on Linux or a named-pipe boundary on Windows. It exposes semantic tools such as status, capabilities, incoming-call wait, turn wait, dial, answer/reject/hang-up, DTMF, speech preparation, and speak. The documented privacy boundary excludes PCM, provider keys, raw ADB data, private paths, contact rows, and raw numbers from MCP ([`docs/RELEASE_STATUS.md`](https://github.com/sidinsearch/AgentCall/blob/main/docs/RELEASE_STATUS.md#mcp-acceptance)).

### Calling and AI model

Hermes or OpenClaw is the reasoning engine; AgentCall is the telephony/audio/policy substrate. The managed voice supervisor keeps one agent session alive for a call rather than restarting a one-shot model process between turns ([`docs/AGENT_VOICE_MODE.md`](https://github.com/sidinsearch/AgentCall/blob/main/docs/AGENT_VOICE_MODE.md)). The code supports provider-backed STT/TTS and an explicitly local Supertonic loopback provider; “local” is therefore a supported option, not proof that every default configuration is fully offline.

### License and distribution

`LICENSE` and `CONTRIBUTING.md` specify **GNU AGPL-3.0-only** ([LICENSE](https://github.com/sidinsearch/AgentCall/blob/main/LICENSE), [CONTRIBUTING](https://github.com/sidinsearch/AgentCall/blob/main/CONTRIBUTING.md#license-and-contribution-terms)). GitHub metadata reported `language=JavaScript`, `default_branch=main`, `76` stars, `25` forks, zero open issues, and AGPL-3.0 as of the research date ([GitHub API](https://api.github.com/repos/sidinsearch/AgentCall)). These are repository counters, not demand or revenue evidence.

Public GitHub releases include Android APK, desktop Debian/Windows packages, and matched Magisk archives for v1.0.0 and v1.0.1; the v1.0.1 release page reported 243 APK, 141 Windows installer, 35 Debian, and 66 Magisk downloads at inspection time ([v1.0.1 release](https://github.com/sidinsearch/AgentCall/releases/tag/v1.0.1)). Download counts are useful interest signals but do not establish active users.

## 2. Build status — claims versus evidence

### Evidence that exists

- The repository has a v1.0.1 release with downloadable artifacts and a release classification of “hardware-qualified v1.0.1” ([release](https://github.com/sidinsearch/AgentCall/releases/tag/v1.0.1), [`docs/RELEASE_STATUS.md`](https://github.com/sidinsearch/AgentCall/blob/main/docs/RELEASE_STATUS.md#classification)).
- The release-status document reports physical USB/cellular/audio/recording qualification on one Xiaomi POCO M2 Pro reference setup, Windows and Linux desktop exercise, and 455 gateway/MCP tests plus 108 desktop tests ([release status](https://github.com/sidinsearch/AgentCall/blob/main/docs/RELEASE_STATUS.md#current-evidence)). Those are maintainer-reported results, not independently reproduced here.
- The checked-out `cli` branch's Node suite ran locally: **457 tests passed, 0 failed, 0 skipped**, in approximately 22.3 seconds. This verifies the runnable Node gateway tests in the present environment, not Android or physical telephony.
- CI workflows install Java 17, Android SDK platform/build tools, Node 22, FFmpeg, locked dependencies, and invoke `verify.sh` on `main` and `cli` pushes ([verify workflow](https://github.com/sidinsearch/AgentCall/blob/main/.github/workflows/verify.yml), [CLI build workflow](https://github.com/sidinsearch/AgentCall/blob/cli/.github/workflows/cli-build.yml)).

### What was not verified here

- The environment had no Android SDK, no `ANDROID_HOME`, and no usable local Gradle/Android build path. `./verify.sh` therefore could not be run end-to-end.
- No APK was present in the local checkout's build outputs. This does **not** prove the published APK was never built: GitHub release assets are evidence that artifacts were published. It only means local reproduction was unavailable.
- Physical calls, Magisk installation, USB pairing, network pairing, Tailscale operation, paid STT/TTS, and device compatibility were not independently run.
- The v1.0.1 release-status document explicitly lists broad device support, production signing, one-hour soak, and parts of the final USB/process-death matrix as remaining gates ([remaining gates](https://github.com/sidinsearch/AgentCall/blob/main/docs/RELEASE_STATUS.md#remaining-distribution-gates)).

### Honest status

`main` should be described as a **published, hardware-qualified single-reference-device USB product**, not a broadly supported Android telephony platform. The claims are stronger than a prototype, but weaker than general-purpose production telephony. “Works” is credible for the documented setup; “works on Android phones” is not established.

## 3. Architecture and the gateway/CLI work

### `main`

The main branch intentionally enforces loopback-only Android listening and ADB ownership. Its architecture document explicitly says the supported product has no SIP, RTP, Asterisk, STUN, LAN listener, Wi-Fi phone transport, or remote MCP service ([product boundary](https://github.com/sidinsearch/AgentCall/blob/main/docs/ARCHITECTURE.md#product-boundary)). `verify.sh` also contains production-boundary checks for wildcard Android listeners, legacy telephony transports, and network permissions ([verify.sh](https://github.com/sidinsearch/AgentCall/blob/main/verify.sh)).

### `cli`

Local git inspection showed `cli` at `bce098a` (2026-09-28), **67 commits ahead of `main`**. The branch changes 36 files and adds roughly 4,129 lines. The work includes:

- `NetworkDeviceClient` and `NetworkBootstrapTransport` on Node;
- Android `NetworkGatewayServer`, `NetworkGatewayService`, and outbound bootstrap client;
- a network device listener and inbound bootstrap server;
- `AGENTCALL_MODE=network`, phone host/port settings, and a no-op network ADB manager;
- `agentcall-cli.js` for status/pair/dial/answer/hang-up/speak/DTMF/configuration paths;
- desktop USB/network mode selection;
- a cloud install script and systemd unit that runs the Node gateway on Debian/Ubuntu;
- pairing/authentication work based on the existing framed protocol and bootstrap crypto.

The design document describes TCP over LAN/Tailscale, default port 27183, optional TLS, mutual authentication, network pairing, and unchanged G2 framing/PCM semantics ([network-mode design](https://github.com/sidinsearch/AgentCall/blob/cli/docs/cli/network-mode-design.md)). The cloud installer defaults to the `cli` branch and requires the operator to configure the phone host ([installer](https://github.com/sidinsearch/AgentCall/blob/cli/packaging/cloud/install.sh)).

**Important distinction:** network mode is substantial implementation work but is not the shipped `main` product. The design document itself ends with a test milestone (“Tests for network mode”), and no public network-mode release was found. The presence of tests and passing Node tests does not prove a phone can pair and carry a real call over Tailscale. Treat that path as **integration candidate / pre-release**, not production fact.

## 4. Equal AI deep dive

### What it does

Equal AI is the closest direct product comparator in India: a consumer mobile call assistant that can answer/screen calls on the user's behalf, explain who called and why, provide live transcripts, recordings, summaries, and post-call actions. Its App Store listing says the user declines a call, Equal AI speaks with the caller, then returns the context; it supports saved and unknown callers and multiple Indian languages ([Apple App Store listing](https://apps.apple.com/in/app/equal-ai-assistant/id6757906431)). The official site currently claims **1M+ daily active users, 25M+ calls handled, and a 4.8 Play Store rating** ([Equal AI](https://www.myequal.ai/)); the figures are company-published and should not be treated as independently audited.

Equal launched its consumer call assistant in October 2025 according to a June 2026 funding announcement. That announcement claims more than 1M monthly active users and 350K daily active users, and says the product is expanding toward a broader Indian AI assistant ([announcement](https://www.analyticsinsight.net/press-release/equal-ai-secures-us-30m-series-b-funding-co-led-by-prosus-ventures-and-tomales-bay-capital-to-scale-indias-ai-assistant)). The official site and press release contain inconsistent-looking MAU/DAU versus “daily active users” wording; report these as company claims, not settled metrics.

### Pricing and tier

Equal does not publish a conventional web pricing table; its `/pricing` and related pages returned 404 during research. The India App Store listing showed in-app “Gold” purchases of **₹149 and ₹249** (multiple entries, likely offer/period variants) ([App Store](https://apps.apple.com/in/app/equal-ai-assistant/id6757906431)). A third-party directory reports a one-week free trial and paid subscription, but the exact billing period and inclusions are not independently clear ([Voice AI Space](https://www.voiceaispace.com/tool/equal-ai)). Do not state ₹149/₹249 as a monthly price without checking the live store checkout.

This is a **consumer subscription app**, not a developer API or self-hosted infrastructure product. Its target is Indian smartphone users who want spam screening, unknown-call handling, multilingual assistance, and call summaries. It is therefore a direct user-experience competitor to an AgentCall “personal call assistant” pitch, but not a direct match for AgentCall's developer/MCP/self-hosted positioning.

### Apparent technical approach

Public product behavior indicates a phone-level call-screening flow: the app integrates with the mobile call experience, answers or handles calls on the user's behalf, streams/produces live conversation output, and returns transcripts/recordings/summaries. The App Store privacy label says identifiers may track the user across apps/sites; contacts, contact info, and identifiers may be linked to the user; usage and diagnostic data may also be collected ([privacy label](https://apps.apple.com/in/app/equal-ai-assistant/id6757906431)).

The exact STT/LLM/TTS providers, audio transport, model hosting, and telephony implementation are **not publicly verified**. The likely cloud pipeline described in AgentCall's own `cli` design is a hypothesis, not evidence about Equal AI. Equal's funding, mobile distribution, language support, and consumer UX are verified signals; its internal architecture is not.

### Capital and competitive implication

A June 2026 announcement reports a **US$30M Series B**, co-led by Prosus Ventures and Tomales Bay Capital, after a reported US$10M Series A ([funding announcement](https://www.analyticsinsight.net/press-release/equal-ai-secures-us-30m-series-b-funding-co-led-by-prosus-ventures-and-tomales-bay-capital-to-scale-indias-ai-assistant)). This is a major resource asymmetry for a solo OSS founder. The reported funding and user numbers are press-release claims, but even the conservative reading is that Equal has distribution, capital, and consumer-market validation AgentCall does not.

## 5. Competitive landscape

Prices are public list prices where an official pricing page exists. “Custom” means no reliable public price was found. Enterprise estimates from blogs are labeled estimates and should not be used for a financial model.

| Product | What it does / target | Published or reported pricing | On-device, privacy, self-hosted angle |
|---|---|---|---|
| **Equal AI** | Consumer mobile call screening, answering, summaries; India-first | App Store lists Gold ₹149/₹249; exact period unclear; third-party source reports one-week trial ([App Store](https://apps.apple.com/in/app/equal-ai-assistant/id6757906431), [directory](https://www.voiceaispace.com/tool/equal-ai)) | No public self-hosted/on-device deployment; privacy label indicates linked identifiers/contacts ([App Store](https://apps.apple.com/in/app/equal-ai-assistant/id6757906431)) |
| **Vapi** | Developer platform for programmable voice agents; builders and scaling teams | Usage-only starts at $0.05/min Vapi hosting; Core $29/mo; Pro 10% of hosting fee with $999/mo minimum; model/telephony costs can be additional ([official pricing](https://vapi.ai/pricing)) | Hosted platform; user controls agents/models/data contractually, but no self-hosted product is advertised on pricing page |
| **Bland AI** | Managed voice agents for developers, teams, enterprise contact centers | Start $0.14/min, Build $0.12/min + $299/mo; enterprise custom; on-prem/VPC listed for enterprise ([official pricing](https://www.bland.ai/pricing)) | Strongest hosted competitor's explicit enterprise private-deployment option; not an on-device consumer product |
| **Retell AI** | Developer voice-agent infrastructure and production call agents | Official page lists Voice AI $0.07–$0.31/min; component pricing includes $0.055/min voice infrastructure plus model/TTS/add-ons; enterprise custom ([official pricing](https://www.retellai.com/pricing)) | Hosted shared/dedicated infrastructure and enterprise controls; no local phone/SIM product |
| **Synthflow** | No/low-code business voice agents and automations | Public pricing changes by plan/usage; reliable current exact figure was not captured from a stable official page; sales/usage plans target SMB and enterprise ([pricing](https://synthflow.ai/pricing)) | Hosted; no meaningful on-device/self-hosted wedge advertised |
| **PolyAI** | Enterprise conversational voice agents / IVR replacement for contact centers | Custom enterprise pricing; no public tier found ([company](https://www.poly.ai/), [pricing review](https://agent-finder.co/reviews/polyai)) | Enterprise deployment/integration focus; not self-hosted/on-device |
| **Sierra** | Outcome-oriented customer-service agents across channels; enterprise | No official public price; third-party reports commonly describe annual enterprise contracts and per-resolution billing, but figures vary ([Sierra](https://www.sierra.ai/), [pricing analysis](https://www.open.cx/ar/blog/sierra-ai-pricing)) | Hosted enterprise agent OS; no self-hosted consumer/device angle |
| **Cresta** | Contact-center AI agent, agent assist, conversation intelligence, knowledge | Custom enterprise pricing; no public price found ([Cresta](https://www.cresta.com/), [pricing overview](https://www.getmacha.com/blog/cresta-ai-complete-guide)) | Enterprise contact-center deployment; not on-device/self-hosted |
| **Sembly** | Meeting/call recording, transcription, summaries, action items; individual/team productivity | Third-party pricing reports Personal free, Professional about $10/mo annual, Team about $20/user/mo; official pricing should be checked before purchase ([Sembly](https://www.sembly.ai/), [review](https://coldiq.com/tools/sembly-ai)) | Cloud meeting intelligence, not a cellular call gateway; no on-device positioning found |
| **Observe.AI** | Contact-center conversation intelligence, QA/coaching, and AI agents; enterprise | Sales-led; third-party source cites an AWS Marketplace module around $69/agent/month, while full platform is custom ([Observe](https://www.observe.ai/), [AWS-price reference](https://www.balto.ai/compare/balto-vs-observe-ai)) | Hosted/enterprise; no consumer self-hosted angle |
| **Regie.ai** | AI sales content, prospecting and sales agents; sales teams/enterprise | Third-party reports range from self-serve Pro around $49/mo to enterprise packages; exact package varies by product ([Regie](https://www.regie.ai/), [pricing report](https://syncgtm.com/review/regie-ai-review)) | Hosted sales automation; not an on-device phone assistant |
| **ElevenLabs Agents / Conversational AI** | Voice-agent platform built on ElevenLabs speech; developers and businesses | ElevenLabs pricing lists Free, Starter $6 after first month, Creator $22, Pro $99, Scale $299, Business $990, Enterprise custom for the broader product; independent 2026 summaries report Agents around $0.08/min before model/telephony ([pricing](https://elevenlabs.io/pricing), [Agents](https://elevenlabs.io/conversational-ai)) | Hosted speech/agent infrastructure; excellent component for AgentCall, not self-hosted telephony |
| **Tel-Agent** | AGPL open-source self-hosted AI phone assistant, connect phone lines to models, MCP; developers/privacy-conscious SMBs | Open source; hosted/commercial terms were not verified from the inspected sources ([GitHub](https://github.com/Dpro-at/Tel-Agent), [site](https://tel-agent.com/)) | Direct OSS/self-hosted competitor. GitHub API showed 1,103 stars, 235 forks, AGPL-3.0 at inspection; likely the clearest demand signal for this wedge |
| **AIReceptionist** | Open-source self-hosted receptionist using OpenAI Realtime, SIP/Twilio/Telnyx, knowledge base and transfers | Open source; API and telephony costs separate ([GitHub](https://github.com/kirklandsig/AIReceptionist)) | Self-hosted control plane, but depends on hosted OpenAI Realtime unless operators substitute components |

The market splits into three different businesses: consumer call screening (Equal AI), developer voice infrastructure (Vapi/Retell/Bland/Synthflow), and enterprise contact-center automation (PolyAI/Sierra/Cresta/Observe). AgentCall should not present itself as a cheaper version of all three.

## 6. Demand evidence and what it does—and does not—prove

- Equal AI's official site claims 1M+ daily active users and 25M+ calls handled; its funding announcement claims 1M+ MAU and 350K+ DAU. The inconsistency means the safe conclusion is **strong company-reported Indian consumer traction**, not audited user scale ([site](https://www.myequal.ai/), [announcement](https://www.analyticsinsight.net/press-release/equal-ai-secures-us-30m-series-b-funding-co-led-by-prosus-ventures-and-tomales-bay-capital-to-scale-indias-ai-assistant)).
- AgentCall's v1.0.1 release download counters reported 243 APK, 141 Windows installer, 35 Debian, and 66 Magisk downloads. This demonstrates some discovery/use, not retention, active installations, or willingness to pay ([release](https://github.com/sidinsearch/AgentCall/releases/tag/v1.0.1)).
- Tel-Agent's public repository had 1,103 stars, 235 forks, and 34 open issues at inspection. Stars are not customers, but this is meaningful evidence that self-hosted AI phone infrastructure has developer interest ([GitHub API](https://api.github.com/repos/Dpro-at/Tel-Agent)).
- Public analyst estimates place the AI voice-agent market in a multi-billion-dollar range, but estimates vary materially by scope. For example, one cited estimate gives about $3.5B in 2026 and roughly 39% annual growth, while broader conversational-AI estimates are larger ([New Market Pitch](https://newmarketpitch.com/blogs/news/ai-voice-agents-market-size), [Brilo summary](https://www.brilo.ai/resources/conversational-ai-statistics)). These are forecasts, not measured addressable market for a one-person OSS product.
- Pricing itself proves willingness to pay: Vapi, Retell, and Bland publish usage rates; enterprise vendors sell custom contracts ([Vapi](https://vapi.ai/pricing), [Retell](https://www.retellai.com/pricing), [Bland](https://www.bland.ai/pricing)). It does not prove that customers will pay for an Android/SIM/USB setup.

**Global demand conclusion:** demand for voice automation is global and real, but the strongest evidence is for hosted business automation and consumer screening. The self-hosted cellular gateway segment is smaller and technically harder; Tel-Agent is the most relevant counter-evidence that it is not empty.

## 7. Strengths, weaknesses, and red flags

### Strengths

- A real, differentiated hardware/software boundary: use the user's SIM and phone rather than buying a cloud number.
- AGPL source, local gateway, explicit policy gates, recording integrity, redacted MCP, and provider choice fit privacy-conscious technical users.
- The product is infrastructure-like: protocol, authenticated controller, device qualification, desktop daemon, MCP, and packaging—not a thin prompt wrapper.
- The existing USB mode is a useful reliability anchor; the network branch reuses the framed protocol instead of inventing a second call stack.
- A developer can make Hermes/OpenClaw perform actual cellular calls through a semantic MCP surface.

### Weaknesses and red flags

- Android protected audio and default-dialer behavior are device/ROM-sensitive. Broad compatibility is expressly not qualified.
- Requiring a dedicated rooted/privileged reference phone, SIM, cable, ADB, desktop, and sometimes Magisk is a large installation funnel versus Equal AI's app install.
- USB-only `main` is inherently local and inconvenient; `cli` network mode adds exposed phone TCP services, pairing, firewall/Tailscale, and operational complexity.
- Hosted competitors own telephony provisioning, uptime, models, observability, and onboarding. AgentCall currently makes the customer own all of those except the gateway software.
- AGPL can deter proprietary embedding and commercial integrators, although it supports a hosted-service reciprocity story.
- Calling, recording consent, robocall rules, telecom restrictions, and caller disclosure vary by jurisdiction. The project should not market autonomous outbound calling globally without legal/product guardrails.
- Equal AI has distribution and reported capital on a different scale. A consumer-app clone is not winnable for a solo founder.
- Network mode has an architectural security risk that must be handled explicitly: the phone listener should be Tailscale/private-interface/firewall constrained, authenticated, rate-limited, and never casually exposed to the public Internet. The branch design mentions these mitigations but public production evidence was not found.

## 8. Business-model verdict

### Product versus service

A pure service/agency—“we answer and operate calls for businesses”—puts AgentCall against hosted agents and human answering services while adding custom telephony, compliance, and integration work. It is feasible to sell first, but it scales with labor and abandons the founder's infrastructure advantage.

A pure self-serve product is strategically better but currently too much setup for normal consumers. The viable sequence is:

1. **Product wedge:** open-source self-hosted cellular gateway for local-agent developers, privacy-sensitive operators, and small teams with a dedicated Android phone.
2. **Paid product layer:** tested device bundle/qualification matrix, one-command installer, backups, remote diagnostics, optional managed relay/control plane, enterprise support, and signed/maintained releases.
3. **Services only as enablement:** paid installation, porting, policy review, and custom integrations that feed product improvements. Do not make manual call operation the core business.

### Hosted versus self-hosted

Self-hosted is the stronger differentiation against Equal AI/Vapi/Retell: customers retain the SIM, phone, recordings, policy, and model choice. It is also the smaller market and has the hardest support burden. A sensible architecture is **self-hosted data plane plus optional hosted control plane**: the phone audio and recordings stay with the operator; hosted components provide remote status, fleet updates, pairing assistance, and billing without becoming the call's mandatory media path.

### Realistically winnable position

Winnable: “Docker/Tailscale/Ollama for your own cellular phone and AI agent,” with a narrow supported device matrix and excellent developer tooling.  
Not winnable in 30 days: “Equal AI for everyone,” a global AI receptionist, a general Vapi replacement, or enterprise contact-center automation.

## 9. Concrete 30-day v1 plan

### Definition of done

One documented reference phone and one Linux host can be installed by a technically capable user, paired over USB and optionally Tailscale, and used by an MCP client to conduct one consented inbound or outbound test call with safe speech, recording, transcript, hang-up, and recovery after reconnect. No claim of broad Android support.

### Days 1–5: freeze the product contract

- Choose one supported phone/Android/privilege tuple; publish a compatibility matrix with “tested,” “untested,” and “unsupported.”
- Keep `main` as the stable USB release; label `cli` experimental until a network integration test is real.
- Define the threat model: Tailscale/private bind, firewall, pairing expiry/rotation, rate limits, no public wildcard exposure, and redacted logs.
- Add a short operator consent/recording/legal checklist for the supported test jurisdictions.

### Days 6–12: make the happy path repeatable

- Add one installer that checks Node/JDK/SDK/ADB/FFmpeg and emits actionable errors.
- Add a simulator/loopback demo that exercises MCP → policy → call state → speech → recording without hardware.
- Produce a single `agentcall doctor`/CLI status command covering phone identity, protocol/auth, audio capability, recording health, provider health, and network reachability.
- Keep the smallest useful test invariant: one runnable end-to-end smoke test plus the existing Node suite.

### Days 13–19: prove network mode, do not broaden it

- Run a real phone-to-host network pairing over a private Tailscale network.
- Test reconnect, stale pairing, wrong secret, host restart, phone restart, packet loss, and port/firewall failures.
- Capture latency, dropped frames, call state, and recording hashes. Do not call the feature production until these artifacts exist.
- Restrict the first network release to Tailscale/private IP; defer public Internet/TLS deployment until the threat model is tested.

### Days 20–25: package the developer experience

- Publish a clean quick start for “phone + Linux + MCP + local/hosted model.”
- Provide one example each for Hermes/OpenClaw and a generic MCP client.
- Publish a reference hardware bill of materials and a troubleshooting matrix.
- Add an import/export backup for controller/policy configuration without exporting recordings or secrets accidentally.

### Days 26–30: sell the wedge and measure reality

- Recruit 10 technical design partners globally: OSS agent users, privacy-sensitive consultants, and small businesses with a dedicated phone.
- Charge for installation/support or a supported hardware kit; do not infer demand from stars alone.
- Measure activation: time to first paired phone, first successful call, week-one retained calls, failure causes, and support minutes per installation.
- Continue only if at least three users complete the core flow without founder intervention and at least one pays for support or the supported distribution. Otherwise narrow the device/market further rather than adding features.

## Sources and verification notes

- Local source of truth: repository files under [`README.md`](https://github.com/sidinsearch/AgentCall/blob/main/README.md), [`docs/ARCHITECTURE.md`](https://github.com/sidinsearch/AgentCall/blob/main/docs/ARCHITECTURE.md), [`docs/RELEASE_STATUS.md`](https://github.com/sidinsearch/AgentCall/blob/main/docs/RELEASE_STATUS.md), [`CONTRIBUTING.md`](https://github.com/sidinsearch/AgentCall/blob/main/CONTRIBUTING.md), [`verify.sh`](https://github.com/sidinsearch/AgentCall/blob/main/verify.sh), and the [`cli` network design](https://github.com/sidinsearch/AgentCall/blob/cli/docs/cli/network-mode-design.md).
- GitHub API: [repository](https://api.github.com/repos/sidinsearch/AgentCall), [releases](https://api.github.com/repos/sidinsearch/AgentCall/releases), [tags](https://api.github.com/repos/sidinsearch/AgentCall/tags).
- External facts are linked inline. Third-party pricing pages and market forecasts are directional; vendor official pages and app-store listings take precedence.
- No credentials, pairing secrets, phone numbers, or private identifiers are included in this report.
