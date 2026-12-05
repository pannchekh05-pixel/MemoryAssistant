# Free-first AI strategy

## Product decision

Memory Assistant must remain usable without a paid AI subscription or paid API key.
The default mode is local-first. No conversation text is sent to a remote AI provider unless
the user explicitly enables a remote provider.

## Important distinction

The current `NarrativeAnalyzer` interface is only a provider boundary. The current
`DisabledNarrativeAnalyzer` is a safe no-op. It is not a local language model and must
not be presented as one.

## Runtime tiers

### Tier 0 — no model configured (always available)

- Capture and store messages locally.
- Keep per-chat chronology and user-approved notes.
- Compose context from confirmed records.
- Run deterministic quality checks that do not require semantic inference.
- Never invent facts to fill gaps.

### Tier 1 — on-device model (target default AI mode)

- Integrate an Android-compatible local inference runtime behind `NarrativeAnalyzer`.
- Download model weights only after an explicit user action and model/license disclosure.
- Keep prompts and outputs on-device.
- Check available memory/storage before loading; provide a clear unsupported-device state.
- Run extraction on message batches, not on every keystroke.
- Persist model/runtime version with analysis provenance.
- Do not silently fall back to a cloud model.

The exact runtime and model are intentionally not selected yet. Android device RAM,
ABI, Android version, model license, model size, and runtime compatibility must be
validated before choosing a binary/model. Do not bundle multi-gigabyte weights in the APK.

### Tier 2 — optional free cloud quota

- Remote provider is opt-in and visibly marked.
- Free quotas and availability are provider-controlled and may change at any time.
- Do not promise unlimited free inference.
- Never require a cloud provider for basic memory storage or browsing.
- No secrets in source control, APK assets, logs, or analytics.

## Privacy and reliability rules

- Every candidate memory must cite message evidence and its originating chat ID.
- Low-confidence or ambiguous candidates stay pending for review.
- Unknown chat identity blocks automatic context injection.
- A provider failure must not block capture or local memory access.
- A provider response must be validated before it reaches the database.
- Remote requests must be bounded and redact unnecessary content.
- User can pause analysis, disable remote inference, export data, and delete a chat.

## Implementation order

1. Preserve the provider-neutral interface and safe no-op.
2. Add a deterministic offline baseline and tests for chat isolation, evidence, and deduplication.
3. Validate a local Android inference runtime on the target phone before integrating it.
4. Add explicit model download, storage checks, cancellation, and model removal.
5. Add optional cloud providers only after local mode works.

## Current status

The repository currently has the provider-neutral interface and safe no-op only.
No on-device model runtime, model download, AI extraction, or cloud provider is integrated yet.
